package homeserv.com.walletservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Utility for validating JWT tokens issued by the .NET Identity Service.
 * Used for service-to-service calls where the API Gateway is not involved.
 */
@Component
public class JwtUtil {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.issuer}")
    private String issuer;

    @Value("${app.jwt.audience}")
    private String audience;

    /**
     * Validate the JWT token and return the claims.
     *
     * @param token the raw JWT string (without "Bearer " prefix)
     * @return parsed claims
     * @throws io.jsonwebtoken.JwtException if the token is invalid or expired
     */
    public Claims validateToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

        return Jwts.parser()
                .verifyWith(key)
                .requireIssuer(issuer)
                .requireAudience(audience)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Extract the user role from JWT claims.
     * The .NET Identity Service stores roles under the Microsoft claim URI.
     */
    public String extractRole(Claims claims) {
        // Try Microsoft-style claim first
        Object roleClaim = claims.get("http://schemas.microsoft.com/ws/2008/06/identity/claims/role");
        if (roleClaim == null) {
            roleClaim = claims.get("role");
        }

        if (roleClaim == null) return "";
        if (roleClaim instanceof String s) return s;
        if (roleClaim instanceof List<?> list && !list.isEmpty()) {
            return list.get(0).toString();
        }
        return roleClaim.toString();
    }
}
