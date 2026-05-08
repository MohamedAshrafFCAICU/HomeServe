package homeserv.com.notificationservice.security;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Holds authenticated user information for the current request.
 * Populated from either API Gateway headers (X-User-*) or JWT claims.
 */
public class UserContext {

    public static final String HEADER_USER_ID          = "X-User-Id";
    public static final String HEADER_USER_EMAIL       = "X-User-Email";
    public static final String HEADER_USER_DISPLAYNAME = "X-User-DisplayName";
    public static final String HEADER_USER_ROLE        = "X-User-Role";
    public static final String HEADER_USER_TYPE        = "X-User-Type";
    public static final String HEADER_USER_PROFESSION  = "X-User-Profession";

    private final String userId;
    private final String email;
    private final String displayName;
    private final String role;
    private final String userType;
    private final String professionType;

    private UserContext(String userId, String email, String displayName,
                        String role, String userType, String professionType) {
        this.userId         = userId;
        this.email          = email;
        this.displayName    = displayName;
        this.role           = role;
        this.userType       = userType;
        this.professionType = professionType;
    }

    public static UserContext fromGatewayHeaders(HttpServletRequest request) {
        return new UserContext(
                request.getHeader(HEADER_USER_ID),
                request.getHeader(HEADER_USER_EMAIL),
                request.getHeader(HEADER_USER_DISPLAYNAME),
                request.getHeader(HEADER_USER_ROLE),
                request.getHeader(HEADER_USER_TYPE),
                request.getHeader(HEADER_USER_PROFESSION)
        );
    }

    public static UserContext fromJwtClaims(String userId, String email, String displayName,
                                            String role, String userType, String professionType) {
        return new UserContext(userId, email, displayName, role, userType, professionType);
    }

    public String getUserId()         { return userId; }
    public String getEmail()          { return email; }
    public String getDisplayName()    { return displayName; }
    public String getRole()           { return role; }
    public String getUserType()       { return userType; }
    public String getProfessionType() { return professionType; }

    public boolean isAuthenticated() {
        return userId != null && !userId.isBlank();
    }

    @Override
    public String toString() {
        return "UserContext{userId='%s', email='%s', role='%s'}"
                .formatted(userId, email, role);
    }
}
