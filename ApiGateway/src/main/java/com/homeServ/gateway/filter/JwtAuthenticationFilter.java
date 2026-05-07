package com.homeServ.gateway.filter;

import com.homeServ.gateway.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtProperties jwtProperties;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public JwtAuthenticationFilter(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();

        for (String excludedPath : jwtProperties.getExcludedPaths()) {
            if (pathMatcher.match(excludedPath, path)) {
                return chain.filter(exchange);
            }
        }

        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return onError(exchange,
                    "Missing or invalid Authorization header",
                    HttpStatus.UNAUTHORIZED);
        }

        String token = authHeader.substring(7);

        try {
            SecretKey key = Keys.hmacShaKeyFor(
                    jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8)
            );

            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .requireIssuer(jwtProperties.getIssuer())
                    .requireAudience(jwtProperties.getAudience())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();


            String userId         = claims.getSubject();

            String email          = claims.get("email",         String.class);

            String displayName    = claims.get("displayName",   String.class);

            String userType       = claims.get("userType",      String.class);

            String professionType = claims.get("professionType",String.class);

            String role           = extractRole(
                    claims.get("http://schemas.microsoft.com/ws/2008/06/identity/claims/role") != null
                            ? claims.get("http://schemas.microsoft.com/ws/2008/06/identity/claims/role")
                            : claims.get("role"));

            ServerWebExchange mutatedExchange = exchange.mutate()
                    .request(r -> r
                            .header("X-User-Id",          nullSafe(userId))
                            .header("X-User-Email",        nullSafe(email))
                            .header("X-User-DisplayName",  nullSafe(displayName))
                            .header("X-User-Type",         nullSafe(userType))
                            .header("X-User-Role",         nullSafe(role))
                            .header("X-User-Profession",   nullSafe(professionType))
                    )
                    .build();

            return chain.filter(mutatedExchange);

        } catch (Exception e) {
            return onError(exchange,
                    "Invalid or expired JWT token: " + e.getMessage(),
                    HttpStatus.UNAUTHORIZED);
        }
    }


    private String extractRole(Object roleClaim) {
        if (roleClaim == null)                 return "";
        if (roleClaim instanceof String s)     return s;
        if (roleClaim instanceof List<?> list && !list.isEmpty())
            return list.get(0).toString();     // take first role
        return roleClaim.toString();
    }

    private String nullSafe(String value) {
        return value != null ? value : "";
    }

    private Mono<Void> onError(ServerWebExchange exchange,
                               String message,
                               HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders()
                .setContentType(MediaType.APPLICATION_JSON);

        String json = """
                {
                  "success": false,
                  "errorCode": "UNAUTHORIZED",
                  "message": "%s",
                  "timestamp": "%s",
                  "path": "%s"
                }
                """.formatted(
                message,
                LocalDateTime.now(),
                exchange.getRequest().getURI().getPath()
        );

        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = exchange.getResponse()
                .bufferFactory().wrap(bytes);

        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}