package homeserv.com.offerservice.dto;

import java.time.LocalDateTime;

public record ApiError(
        boolean success,
        String errorCode,
        String message,
        LocalDateTime timestamp
) {
    public static ApiError of(String code, String message) {
        return new ApiError(false, code, message, LocalDateTime.now());
    }
}
