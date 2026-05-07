package homeserv.com.bookingservice.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import homeserv.com.bookingservice.config.AppProperties;
import homeserv.com.bookingservice.dto.OfferDTO;
import homeserv.com.bookingservice.exceptions.ClientException;
import homeserv.com.bookingservice.exceptions.InternalServerException;
import homeserv.com.bookingservice.exceptions.NotFoundException;

import homeserv.com.bookingservice.servicesContract.IOfferClient;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.Logger;

@Stateless
public class OfferClient implements IOfferClient {

    private static final Logger log = Logger.getLogger(OfferClient.class.getName());

    @EJB
    private AppProperties appProperties;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    /**
     * Fetch a single offer by ID from OfferService.
     */
    public OfferDTO getOfferById(Long offerId) {
        String url = appProperties.getOfferServiceUrl() + "/offers/" + offerId;
        log.info("GET offer → " + url);

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(10))
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), OfferDTO.class);
            } else if (response.statusCode() == 404) {
                throw new NotFoundException("Offer not found with id: " + offerId);
            } else {
                throw new InternalServerException(
                        "OfferService returned status " + response.statusCode()
                                + ": " + response.body());
            }
        } catch (NotFoundException | InternalServerException e) {
            throw e;
        } catch (Exception e) {
            throw new InternalServerException("Failed to reach OfferService", e);
        }
    }

    /**
     * Search for matching offers by category, date, and max price.
     * Used for service request matching.
     */
    public List<OfferDTO> findMatchingOffers(String category, LocalDate date, BigDecimal maxPrice) {
        String url = appProperties.getOfferServiceUrl() + "/offers/search"
                + "?category=" + URLEncoder.encode(category, StandardCharsets.UTF_8)
                + "&date=" + date.toString()
                + "&maxPrice=" + maxPrice.toPlainString();
        log.info("GET matching offers → " + url);

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(10))
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(),
                        new TypeReference<List<OfferDTO>>() {});
            } else {
                log.warning("OfferService search returned status " + response.statusCode());
                return List.of();
            }
        } catch (Exception e) {
            log.severe("Failed to search offers: " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Mark an offer as booked in OfferService.
     */
    public boolean markOfferBooked(Long offerId) {
        String url = appProperties.getOfferServiceUrl() + "/offers/" + offerId + "/book";

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .PUT(HttpRequest.BodyPublishers.noBody())
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(10))
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200 || response.statusCode() == 204) {
                log.info("Offer " + offerId + " marked as BOOKED");
                return true;
            }

            if (response.statusCode() == 409) {
                // Conflict — caller must rollback
                throw new ClientException(
                        "Offer " + offerId + " is no longer available (409)");
            }

            if (response.statusCode() >= 500) {
                // Infrastructure failure — caller must retry via MQ
                throw new InternalServerException(
                        "Offer Service error " + response.statusCode()
                                + " for offerId=" + offerId);
            }

            // Unexpected status
            throw new InternalServerException(
                    "Unexpected response " + response.statusCode()
                            + " from Offer Service");

        } catch (ClientException | InternalServerException e) {
            throw e; // let caller handle these explicitly
        } catch (Exception e) {
            // Network timeout, connection refused, etc.
            // Treat same as 5xx — retry via MQ
            throw new InternalServerException(
                    "Failed to reach Offer Service: " + e.getMessage(), e);
        }
    }

    /**
     * Release a booked offer back to available (rollback scenario).
     */
    public boolean releaseOffer(Long offerId)
    {
        String url = appProperties.getOfferServiceUrl() + "/offers/" + offerId + "/release";
        log.info("PUT release offer → " + url);

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .PUT(HttpRequest.BodyPublishers.noBody())
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(10))
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200 || response.statusCode() == 204;
        } catch (Exception e) {
            log.severe("Failed to release offer: " + e.getMessage());
            return false;
        }
    }
}
