package homeserv.com.bookingservice.exceptions;

public class InsufficientBalanceException extends _BaseCustomizedException {
    private static final int HTTP_STATUS = 402;

    public InsufficientBalanceException() {
        super("Insufficient wallet balance to complete this booking.", HTTP_STATUS);
    }

    public InsufficientBalanceException(String description) {
        super(description, HTTP_STATUS);
    }
}