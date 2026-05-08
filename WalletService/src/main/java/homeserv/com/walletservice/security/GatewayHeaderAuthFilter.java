package homeserv.com.walletservice.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Dual-mode authentication filter that supports two authentication paths:
 *
 * <p><b>Path 1 — API Gateway:</b> The gateway validates the JWT and forwards
 * user info as X-User-* headers. This filter trusts those headers.</p>
 *
 * <p><b>Path 2 — Service-to-Service:</b> The calling service (e.g., BookingService)
 * forwards the raw JWT token in the Authorization header. This filter validates
 * it directly using {@link JwtUtil}.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GatewayHeaderAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // Path 1: Check for API Gateway headers
        String gatewayUserId = request.getHeader(UserContext.HEADER_USER_ID);
        if (gatewayUserId != null && !gatewayUserId.isBlank()) {
            UserContext userContext = UserContext.fromGatewayHeaders(request);
            setAuthentication(userContext);
            log.debug("Authenticated via gateway headers: {}", userContext);
            filterChain.doFilter(request, response);
            return;
        }

        // Path 2: Check for JWT token (service-to-service)
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                Claims claims = jwtUtil.validateToken(token);

                UserContext userContext = UserContext.fromJwtClaims(
                        claims.getSubject(),
                        claims.get("email", String.class),
                        claims.get("displayName", String.class),
                        jwtUtil.extractRole(claims),
                        claims.get("userType", String.class),
                        claims.get("professionType", String.class)
                );

                setAuthentication(userContext);
                log.debug("Authenticated via JWT token: {}", userContext);
            } catch (Exception e) {
                log.warn("JWT validation failed: {}", e.getMessage());
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }

    private void setAuthentication(UserContext userContext) {
        String role = userContext.getRole();
        List<SimpleGrantedAuthority> authorities = (role != null && !role.isBlank())
                ? List.of(new SimpleGrantedAuthority("ROLE_" + role))
                : List.of();

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(userContext, null, authorities);

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
