package homeserv.com.bookingservice.services;

import homeserv.com.bookingservice.dto.*;
import homeserv.com.bookingservice.entities.Booking;
import homeserv.com.bookingservice.entities.BookingStatus;
import homeserv.com.bookingservice.exceptions.*;
import homeserv.com.bookingservice.messaging.BookingEventProducer;
import homeserv.com.bookingservice.repositoriesContract.IBookingRepository;
import homeserv.com.bookingservice.security.SecurityContext;
import homeserv.com.bookingservice.servicesContract.IBookingService;

import homeserv.com.bookingservice.servicesContract.IOfferClient;
import homeserv.com.bookingservice.servicesContract.IWalletClient;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;


@Stateless
public class BookingServiceBean implements IBookingService {

    private static final Logger log = Logger.getLogger(BookingServiceBean.class.getName());

    @EJB
    private IBookingRepository bookingRepository;

    @EJB(beanName = "OfferClientMocked")
    private IOfferClient offerClient;

    @EJB(beanName = "WalletClientMocked")
    private IWalletClient walletClient;

    @EJB
    private BookingEventProducer eventProducer;

    @Override
    public BookingResponse createBooking(SecurityContext securityContext, BookingRequest request)
    {
        log.info("Creating booking for customer=" + securityContext.getUserId() + " offerId=" + request.getOfferId());

        OfferDTO offer;
        try
        {
            offer = offerClient.getOfferById(request.getOfferId());
        }
        catch (NotFoundException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            throw new InternalServerException("Failed to fetch offer details", e);
        }

        if (offer.getStatus() != null && !"AVAILABLE".equalsIgnoreCase(offer.getStatus()))
        {
            BookingEventMessage rejectMsg = buildEventMessage(null, securityContext, offer, "Offer is not available (status: " + offer.getStatus() + ")");
            eventProducer.publishBookingRejected(rejectMsg);
            throw new ClientException("Offer " + offer.getId() + " is not available (status: " + offer.getStatus() + ")");
        }

        WalletDTO wallet;
        try
        {
            wallet = walletClient.getBalance(securityContext.getUserId());
        }
        catch (NotFoundException e)
        {
            throw new ClientException("Wallet not found. Please create a wallet first.");
        }
        catch (Exception e)
        {
            throw new InternalServerException("Failed to check wallet balance", e);
        }

        if (wallet.getBalance().compareTo(offer.getPrice()) < 0)
        {
            BookingEventMessage rejectMsg = buildEventMessage(null, securityContext, offer, "Insufficient balance. Required: " + offer.getPrice() + ", Available: " + wallet.getBalance());
            eventProducer.publishBookingRejected(rejectMsg);
            throw new InsufficientBalanceException("Insufficient balance. Required: " + offer.getPrice() + ", Available: " + wallet.getBalance());
        }

        try
        {
            offerClient.markOfferBooked(offer.getId());
            log.info("Offer marked as BOOKED. offerId=" + offer.getId());
        }
        catch (ClientException e)
        {
            BookingEventMessage rejectMsg = buildEventMessage(null, securityContext, offer, "Offer was just taken by another customer");
            eventProducer.publishBookingRejected(rejectMsg);
            throw new ClientException("Offer is no longer available");
        }
        catch (Exception e)
        {
            throw new InternalServerException("Failed to book offer", e);
        }

        try
        {
            walletClient.debit(securityContext.getUserId(), offer.getPrice());
        }
        catch (InsufficientBalanceException e)
        {

            offerClient.releaseOffer(offer.getId());
            BookingEventMessage rejectMsg = buildEventMessage(null, securityContext, offer, "Balance changed during booking. Please try again.");
            eventProducer.publishBookingRejected(rejectMsg);
            throw e;
        }
        catch (Exception e)
        {
            offerClient.releaseOffer(offer.getId());
            BookingEventMessage failMsg = buildEventMessage(null, securityContext, offer, "Payment debit failed: " + e.getMessage());
            eventProducer.publishPaymentFailed(failMsg);
            eventProducer.publishBookingRejected(failMsg);
            throw new InternalServerException("Payment processing failed", e);
        }

        Booking booking = new Booking();
        booking.setCustomerId(securityContext.getUserId());
        booking.setCustomerName(securityContext.getDisplayName());
        booking.setOfferId(offer.getId());
        booking.setProviderId(offer.getProviderId());
        booking.setProviderName(offer.getProviderName());
        booking.setCategory(offer.getCategory());
        booking.setServiceDate(offer.getAvailableDate());
        booking.setAmount(offer.getPrice());
        booking.setStatus(BookingStatus.CONFIRMED);

        try
        {
            booking = bookingRepository.save(booking);
        }
        catch (Exception e)
        {
            log.log(Level.SEVERE, "Failed to persist booking, rolling back", e);
            offerClient.releaseOffer(offer.getId());
            walletClient.refund(securityContext.getUserId(), offer.getPrice());
            BookingEventMessage failMsg = buildEventMessage(null, securityContext, offer, "Booking persistence failed. Payment refunded.");
            eventProducer.publishPaymentFailed(failMsg);
            eventProducer.publishBookingRejected(failMsg);
            throw new InternalServerException("Failed to create booking. Payment has been refunded.", e);
        }

        BookingEventMessage confirmedMsg = buildEventMessage(booking, securityContext, offer, "Booking confirmed! Service: " + offer.getCategory() + " on " + offer.getAvailableDate() + ". Amount: $" + offer.getPrice());
        eventProducer.publishBookingConfirmed(confirmedMsg);

        log.info("Booking created successfully: id=" + booking.getId());
        return BookingResponse.fromEntity(booking);
    }

    @Override
    public BookingResponse getBookingById(Long id)
    {
        Booking booking = bookingRepository.findById(id);
        if (booking == null) {
            throw new NotFoundException("Booking not found with id: " + id);
        }
        return BookingResponse.fromEntity(booking);
    }

    @Override
    public List<BookingResponse> getCustomerBookings(String customerId)
    {
        return bookingRepository.findByCustomerId(customerId)
                .stream()
                .map(BookingResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingResponse> getProviderBookings(String providerId)
    {
        return bookingRepository.findByProviderId(providerId)
                .stream()
                .map(BookingResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingResponse> getProviderCompletedBookings(String providerId)
    {
        return bookingRepository.findByProviderIdAndStatus(providerId, BookingStatus.COMPLETED)
                .stream()
                .map(BookingResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingResponse> getProviderPendingBookings(String providerId)
    {
        return bookingRepository.findByProviderIdAndStatus(providerId, BookingStatus.CONFIRMED)
                .stream()
                .map(BookingResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<BookingResponse> getAllBookings()
    {
        return bookingRepository.findAll()
                .stream()
                .map(BookingResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public BookingResponse completeBooking(SecurityContext securityContext, Long bookingId)
    {
        Booking booking = bookingRepository.findById(bookingId);

        if (booking == null)
            throw new NotFoundException("Booking not found with id: " + bookingId);

        if (!booking.getProviderId().equals(securityContext.getUserId()))
            throw new ForbiddenException("You can only complete your own bookings");

        if (booking.getStatus() != BookingStatus.CONFIRMED)
            throw new ClientException("Only CONFIRMED bookings can be marked as completed");

        booking.setStatus(BookingStatus.COMPLETED);
        booking = bookingRepository.update(booking);

        return BookingResponse.fromEntity(booking);
    }

    private BookingEventMessage buildEventMessage(Booking booking, SecurityContext securityContext, OfferDTO offer, String message)
    {
        BookingEventMessage msg = new BookingEventMessage();
        msg.setBookingId(booking != null ? booking.getId() : null);
        msg.setCustomerId(securityContext.getUserId());
        msg.setCustomerName(securityContext.getDisplayName());
        msg.setProviderId(offer.getProviderId());
        msg.setProviderName(offer.getProviderName());
        msg.setOfferId(offer.getId());
        msg.setCategory(offer.getCategory());
        msg.setAmount(offer.getPrice());
        msg.setServiceDate(offer.getAvailableDate());
        msg.setMessage(message);
        msg.setTimestamp(LocalDateTime.now());
        return msg;
    }
}
