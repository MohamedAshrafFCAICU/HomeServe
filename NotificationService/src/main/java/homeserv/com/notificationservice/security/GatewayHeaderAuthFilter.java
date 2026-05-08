package homeserv.com.notificationservice.security;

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
 * Dual-mode authentication filter:
 * Path 1 — API Gateway forwards X-User-* headers.
 * Path 2 — Service-to-service forwards JWT in Authorization header.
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

        String gatewayUserId = request.getHeader(UserContext.HEADER_USER_ID);
        if (gatewayUserId != null && !gatewayUserId.isBlank()) {
            UserContext userContext = UserContext.fromGatewayHeaders(request);
            setAuthentication(userContext);
            log.debug("Authenticated via gateway headers: {}", userContext);
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                Claims claims = jwtUtil.validateToken(authHeader.substring(7));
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
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(userContext, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
