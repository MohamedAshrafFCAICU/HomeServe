package homeserv.com.bookingservice.security;

import jakarta.enterprise.context.RequestScoped;

/**
 * CDI-managed holder for the SecurityContext, populated by AuthorizationFilter
 * and consumed by JAX-RS resource classes.
 * This avoids the need to inject ContainerRequestContext into CDI-proxied resources.
 */
@RequestScoped
public class SecurityContextHolder {

    private SecurityContext securityContext;

    public SecurityContext getSecurityContext() {
        return securityContext;
    }

    public void setSecurityContext(SecurityContext securityContext) {
        this.securityContext = securityContext;
    }
}
