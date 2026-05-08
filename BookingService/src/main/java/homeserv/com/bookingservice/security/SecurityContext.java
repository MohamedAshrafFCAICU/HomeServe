package homeserv.com.bookingservice.security;

import jakarta.ws.rs.container.ContainerRequestContext;

public class SecurityContext {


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
    private final String authToken;


    private SecurityContext(String userId, String email, String displayName,
                            String role, String userType, String professionType,
                            String authToken) {
        this.userId         = userId;
        this.email          = email;
        this.displayName    = displayName;
        this.role           = role;
        this.userType       = userType;
        this.professionType = professionType;
        this.authToken      = authToken;
    }

    public static SecurityContext from(ContainerRequestContext ctx) {
        return new SecurityContext(
                ctx.getHeaderString(HEADER_USER_ID),
                ctx.getHeaderString(HEADER_USER_EMAIL),
                ctx.getHeaderString(HEADER_USER_DISPLAYNAME),
                ctx.getHeaderString(HEADER_USER_ROLE),
                ctx.getHeaderString(HEADER_USER_TYPE),
                ctx.getHeaderString(HEADER_USER_PROFESSION),
                ctx.getHeaderString("Authorization")
        );
    }

    public static SecurityContext Instance(
            String userId,
            String email,
            String displayName,
            String role,
            String userType,
            String professionType
    ) {
        return new SecurityContext(
                userId,
                email,
                displayName,
                role,
                userType,
                professionType,
                null
        );
    }


    public String getUserId()          { return userId; }
    public String getEmail()           { return email; }
    public String getDisplayName()     { return displayName; }
    public String getRole()            { return role; }
    public String getUserType()        { return userType; }
    public String getProfessionType()  { return professionType; }
    public String getAuthToken()       { return authToken; }


    public boolean isCustomer() {
        return "Customer".equalsIgnoreCase(role);
    }

    public boolean isServiceProvider() {
        return "ServiceProvider".equalsIgnoreCase(role);
    }

    public boolean isAdmin() {
        return "Admin".equalsIgnoreCase(role);
    }

    public boolean isAuthenticated() {
        return userId != null && !userId.isBlank();
    }

    @Override
    public String toString() {
        return "SecurityContext{userId='%s', email='%s', role='%s', userType='%s', profession='%s'}"
                .formatted(userId, email, role, userType, professionType);
    }
}