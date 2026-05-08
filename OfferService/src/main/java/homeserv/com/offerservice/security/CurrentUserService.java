package homeserv.com.offerservice.security;

import homeserv.com.offerservice.exception.ForbiddenException;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserService {

    public CurrentUser requireUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getPrincipal() == null
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new ForbiddenException("Authentication is required");
        }

        String userId = authentication.getPrincipal().toString();
        String displayName = userId;
        String professionType = "";

        if (authentication.getDetails() instanceof Map<?, ?> details) {
            Object display = details.get("displayName");
            Object profession = details.get("professionType");
            if (display != null && !display.toString().isBlank()) {
                displayName = display.toString();
            }
            if (profession != null) {
                professionType = profession.toString();
            }
        }

        return new CurrentUser(userId, displayName, professionType);
    }
}
