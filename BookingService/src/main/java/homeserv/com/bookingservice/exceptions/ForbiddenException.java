package homeserv.com.bookingservice.exceptions;

public class ForbiddenException extends _BaseCustomizedException {
    private static final int HTTP_STATUS = 403;

    public ForbiddenException(String description) {
        super(description, HTTP_STATUS);
    }
}