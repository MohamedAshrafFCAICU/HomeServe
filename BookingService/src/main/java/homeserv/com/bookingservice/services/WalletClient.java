package homeserv.com.bookingservice.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import homeserv.com.bookingservice.config.AppProperties;
import homeserv.com.bookingservice.dto.WalletDTO;
import homeserv.com.bookingservice.exceptions.ClientException;
import homeserv.com.bookingservice.exceptions.InsufficientBalanceException;
import homeserv.com.bookingservice.exceptions.InternalServerException;
import homeserv.com.bookingservice.exceptions.NotFoundException;

import homeserv.com.bookingservice.servicesContract.IWalletClient;
import homeserv.com.bookingservice.security.SecurityContextHolder;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.logging.Logger;

@Stateless
public class WalletClient implements IWalletClient {

    private static final Logger log = Logger.getLogger(WalletClient.class.getName());

    @EJB
    private AppProperties appProperties;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    @Inject
    private SecurityContextHolder securityContextHolder;

    /**
     * Get current wallet balance for a user.
     */
    public WalletDTO getBalance(String userId) {
        String url = appProperties.getWalletServiceUrl() + "/wallet/" + userId + "/balance";
        log.info("GET wallet balance → " + url);

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .header("Content-Type", "application/json")
                    .header("Authorization", getAuthToken())
                    .timeout(Duration.ofSeconds(10))
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(), WalletDTO.class);
            } else if (response.statusCode() == 404) {
                throw new NotFoundException("Wallet not found for user: " + userId);
            } else {
                throw new InternalServerException(
                        "WalletService returned status " + response.statusCode()
                                + ": " + response.body());
            }
        } catch (NotFoundException | InternalServerException e) {
            throw e;
        } catch (Exception e) {
            throw new InternalServerException("Failed to reach WalletService", e);
        }
    }

    /**
     * Debit (deduct) an amount from the user's wallet.
     * Returns true if successful, throws on failure.
     */
    public boolean debit(String userId, BigDecimal amount) {
        String url = appProperties.getWalletServiceUrl() + "/wallet/debit";
        log.info("POST wallet debit → " + url + " userId=" + userId + " amount=" + amount);

        try {
            String body = mapper.writeValueAsString(
                    java.util.Map.of("userId", userId, "amount", amount));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .header("Content-Type", "application/json")
                    .header("Authorization", getAuthToken())
                    .timeout(Duration.ofSeconds(10))
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200 || response.statusCode() == 204) {
                log.info("Wallet debit successful for userId=" + userId);
                return true;
            } else if (response.statusCode() == 402 || response.statusCode() == 400) {
                // Parse error message from response if possible
                String msg = "Insufficient balance";
                try {
                    JsonNode node = mapper.readTree(response.body());
                    if (node.has("message")) msg = node.get("message").asText();
                } catch (Exception ignored) {}
                throw new InsufficientBalanceException(msg);
            } else {
                throw new InternalServerException(
                        "WalletService debit failed with status " + response.statusCode()
                                + ": " + response.body());
            }
        } catch (InsufficientBalanceException | InternalServerException e) {
            throw e;
        } catch (Exception e) {
            throw new InternalServerException("Failed to reach WalletService for debit", e);
        }
    }

    /**
     * Refund an amount back to the user's wallet (rollback).
     */
    public boolean refund(String userId, BigDecimal amount) {
        String url = appProperties.getWalletServiceUrl() + "/wallet/refund";
        log.info("POST wallet refund → " + url + " userId=" + userId + " amount=" + amount);

        try {
            String body = mapper.writeValueAsString(
                    java.util.Map.of("userId", userId, "amount", amount));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .header("Content-Type", "application/json")
                    .header("Authorization", getAuthToken())
                    .timeout(Duration.ofSeconds(10))
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200 || response.statusCode() == 204) {
                log.info("Wallet refund successful for userId=" + userId);
                return true;
            } else {
                log.severe("Wallet refund FAILED for userId=" + userId
                        + " status=" + response.statusCode());
                return false;
            }
        } catch (Exception e) {
            log.severe("Wallet refund exception for userId=" + userId + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieve the Authorization header from the current request's SecurityContext
     * so it can be forwarded to downstream services.
     */
    private String getAuthToken() {
        if (securityContextHolder != null
                && securityContextHolder.getSecurityContext() != null
                && securityContextHolder.getSecurityContext().getAuthToken() != null) {
            return securityContextHolder.getSecurityContext().getAuthToken();
        }
        return "";
    }
}
