package homeserv.com.bookingservice.services;

import homeserv.com.bookingservice.dto.*;
import homeserv.com.bookingservice.entities.*;
import homeserv.com.bookingservice.exceptions.*;
import homeserv.com.bookingservice.messaging.BookingEventProducer;
import homeserv.com.bookingservice.repositoriesContract.IBookingRepository;
import homeserv.com.bookingservice.repositoriesContract.IServiceRequestRepository;
import homeserv.com.bookingservice.security.SecurityContext;
import homeserv.com.bookingservice.servicesContract.IBookingService;
import homeserv.com.bookingservice.servicesContract.IOfferClient;
import homeserv.com.bookingservice.servicesContract.IServiceRequestService;

import homeserv.com.bookingservice.servicesContract.IWalletClient;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Stateless
public class ServiceRequestServiceBean implements IServiceRequestService {

    private static final Logger log = Logger.getLogger(ServiceRequestServiceBean.class.getName());

    @EJB
    private IBookingService bookingService;

    @EJB
    private IServiceRequestRepository serviceRequestRepository;

    @EJB
    private IBookingRepository bookingRepository;

    @EJB(beanName = "OfferClientMocked")
    private IOfferClient offerClient;

    @EJB(beanName = "WalletClientMocked")
    private IWalletClient walletClient;

    @EJB
    private BookingEventProducer eventProducer;

    @Override
    public ServiceRequestResponse createServiceRequest(SecurityContext securityContext, ServiceRequestDTO dto)
    {
        log.info("Creating service request for customer=" + securityContext.getUserId() + " category=" + dto.getCategory());

        ServiceRequest sr = new ServiceRequest();
        sr.setCustomerId(securityContext.getUserId());
        sr.setCustomerName(securityContext.getDisplayName());
        sr.setCategory(dto.getCategory());
        sr.setMaxPrice(dto.getMaxPrice());
        sr.setRequiredDate(dto.getRequiredDate());
        sr.setStatus(ServiceRequestStatus.OPEN);

        try
        {
            List<OfferDTO> matches = offerClient.findMatchingOffers(dto.getCategory(), dto.getRequiredDate(), dto.getMaxPrice());

            if (!matches.isEmpty())
            {
                OfferDTO bestMatch = matches.get(0);
                sr.setStatus(ServiceRequestStatus.MATCHED);
                sr.setMatchedOfferId(bestMatch.getId());
                sr.setMatchedProviderId(bestMatch.getProviderId());
                sr.setMatchedProviderName(bestMatch.getProviderName());
                log.info("Auto-matched with offer id=" + bestMatch.getId() + " provider=" + bestMatch.getProviderName());

                BookingEventMessage notifyMsg = new BookingEventMessage();
                notifyMsg.setCustomerId(securityContext.getUserId());
                notifyMsg.setCustomerName(securityContext.getDisplayName());
                notifyMsg.setProviderId(bestMatch.getProviderId());
                notifyMsg.setProviderName(bestMatch.getProviderName());
                notifyMsg.setOfferId(bestMatch.getId());
                notifyMsg.setCategory(dto.getCategory());
                notifyMsg.setAmount(bestMatch.getPrice());
                notifyMsg.setServiceDate(dto.getRequiredDate());
                notifyMsg.setMessage("New service request matching your offer! Category: " + dto.getCategory() + ", Max Budget: $" + dto.getMaxPrice() + ", Date: " + dto.getRequiredDate());
                notifyMsg.setTimestamp(LocalDateTime.now());
                notifyMsg.setEventType("service.request.matched");
                notifyMsg.setStatus("MATCHED");
                eventProducer.publishBookingConfirmed(notifyMsg);
            }
            else
            {
                log.info("No matching offers found for request. Status remains OPEN.");
            }
        }
        catch (Exception e)
        {
            log.log(Level.WARNING, "Failed to auto-match offers, request saved as OPEN", e);
        }

        sr = serviceRequestRepository.save(sr);
        log.info("Service request created: id=" + sr.getId() + " status=" + sr.getStatus());
        return ServiceRequestResponse.fromEntity(sr);
    }

    @Override
    public ServiceRequestResponse getServiceRequestById(Long id)
    {
        ServiceRequest sr = serviceRequestRepository.findById(id);
        if (sr == null) {
            throw new NotFoundException("Service request not found with id: " + id);
        }
        return ServiceRequestResponse.fromEntity(sr);
    }

    @Override
    public List<ServiceRequestResponse> getCustomerServiceRequests(String customerId)
    {
        return serviceRequestRepository.findByCustomerId(customerId)
                .stream()
                .map(ServiceRequestResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<ServiceRequestResponse> getMatchingRequests(String category)
    {
        return serviceRequestRepository.findOpenByCategory(category)
                .stream()
                .map(ServiceRequestResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public BookingResponse acceptServiceRequest(SecurityContext securityContext, Long requestId) {
        log.info("Provider " + securityContext.getUserId() + " accepting service request id=" + requestId);

        ServiceRequest sr = serviceRequestRepository.findById(requestId);
        if (sr == null) {
            throw new NotFoundException("Service request not found with id: " + requestId);
        }

        if (sr.getStatus() != ServiceRequestStatus.OPEN
                && sr.getStatus() != ServiceRequestStatus.MATCHED) {
            throw new ClientException("Service request is not available for acceptance (status: "
                    + sr.getStatus() + ")");
        }

        if (sr.getStatus() == ServiceRequestStatus.MATCHED
                && !securityContext.getUserId().equals(sr.getMatchedProviderId())) {
            throw new UnAuthorizedException(
                    "This request is already matched with another provider");
        }

        Long offerId = sr.getMatchedOfferId();
        if (offerId == null)
        {

            try
            {
                List<OfferDTO> providerOffers = offerClient.findMatchingOffers(sr.getCategory(), sr.getRequiredDate(), sr.getMaxPrice());
                OfferDTO providerOffer = providerOffers.stream()
                        .filter(o -> o.getProviderId().equals(securityContext.getUserId()))
                        .findFirst()
                        .orElse(null);

                if (providerOffer == null) {
                    throw new ClientException("No available offer found matching this request for your account");
                }
                offerId = providerOffer.getId();
            }
            catch (ClientException e) {
                throw e;
            }
            catch (Exception e) {
                throw new InternalServerException("Failed to find matching offer", e);
            }
        }

        SecurityContext customerContext = SecurityContext.Instance(
                sr.getCustomerId(),
                null,
                sr.getCustomerName(),
                "CUSTOMER",
                "CUSTOMER",
                null
        );

        BookingRequest bookingRequest = new BookingRequest();
        bookingRequest.setOfferId(offerId);

        BookingResponse booking;
        try
        {
            booking = bookingService.createBooking(customerContext, bookingRequest);
        }
        catch (InsufficientBalanceException | ClientException e)
        {
            sr.setStatus(ServiceRequestStatus.REJECTED);
            serviceRequestRepository.update(sr);
            throw e;
        }
        catch (Exception e)
        {
            sr.setStatus(ServiceRequestStatus.REJECTED);
            serviceRequestRepository.update(sr);
            throw e;
        }

        sr.setStatus(ServiceRequestStatus.ACCEPTED);
        sr.setMatchedOfferId(offerId);
        sr.setMatchedProviderId(securityContext.getUserId());
        sr.setMatchedProviderName(securityContext.getDisplayName());
        sr.setBookingId(booking.getId());
        serviceRequestRepository.update(sr);

        log.info("✅ Service request accepted and booking created: bookingId=" + booking.getId());
        return booking;

    }

    @Override
    public List<ServiceRequestResponse> getAllServiceRequests()
    {
        return serviceRequestRepository.findAll()
                .stream()
                .map(ServiceRequestResponse::fromEntity)
                .collect(Collectors.toList());
    }
}
