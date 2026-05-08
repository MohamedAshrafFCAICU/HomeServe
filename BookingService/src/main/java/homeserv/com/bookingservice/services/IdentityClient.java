package homeserv.com.bookingservice.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import homeserv.com.bookingservice.config.AppProperties;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
public class IdentityClient {

    private static final Logger log = Logger.getLogger(IdentityClient.class.getName());

    @EJB
    private AppProperties appProperties;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Fetch all admin user IDs from the Identity Service.
     * Used for payment failure notifications.
     */
    public List<String> getAllAdminIds() {
        String url = appProperties.getIdentityServiceUrl() + "/Admin/admin-ids";
        log.info("GET admin IDs → " + url);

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
                List<String> adminIds = mapper.readValue(response.body(),
                        new TypeReference<List<String>>() {});
                log.info("Fetched " + adminIds.size() + " admin IDs from Identity Service");
                return adminIds;
            } else {
                log.warning("Identity Service returned status " + response.statusCode()
                        + " for admin-ids: " + response.body());
                return Collections.emptyList();
            }
        } catch (Exception e) {
            log.log(Level.SEVERE, "Failed to fetch admin IDs from Identity Service", e);
            return Collections.emptyList();
        }
    }
}
