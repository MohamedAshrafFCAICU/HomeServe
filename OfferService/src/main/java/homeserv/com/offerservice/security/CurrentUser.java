package homeserv.com.offerservice.security;

public record CurrentUser(
        String userId,
        String displayName,
        String professionType
) {
}
