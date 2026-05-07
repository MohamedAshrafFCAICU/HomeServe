package homeserv.com.bookingservice.security;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.logging.Logger;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class AuthorizationFilter implements ContainerRequestFilter {

    private static final Logger log =
            Logger.getLogger(AuthorizationFilter.class.getName());

    public static final String SECURITY_CONTEXT_PROPERTY = "securityContext";

    @Inject
    private SecurityContextHolder securityContextHolder;

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {

        String path = requestContext.getUriInfo().getPath();

        if (path.contains("health")) {
            log.fine("Health check — skipping auth");
            return;
        }

        SecurityContext security = SecurityContext.from(requestContext);

        if (!security.isAuthenticated()) {
            log.warning("REJECTED — Missing Gateway headers. Path: " + path);
            requestContext.abortWith(
                    Response.status(Response.Status.UNAUTHORIZED)
                            .type(MediaType.APPLICATION_JSON)
                            .entity(buildError(
                                    "UNAUTHORIZED",
                                    "Request must pass through the API Gateway"
                            ))
                            .build()
            );
            return;
        }

        requestContext.setProperty(SECURITY_CONTEXT_PROPERTY, security);
        securityContextHolder.setSecurityContext(security);

        log.fine("Request authorized → " + security);
    }

    private String buildError(String code, String message) {
        return """
                {
                  "success": false,
                  "errorCode": "%s",
                  "message": "%s",
                  "timestamp": "%s"
                }
                """.formatted(code, message, LocalDateTime.now());
    }
}