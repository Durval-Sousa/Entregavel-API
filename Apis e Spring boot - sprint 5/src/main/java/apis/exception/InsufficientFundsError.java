package apis.exception;

public class InsufficientFundsError extends BusinessException {

    public InsufficientFundsError(String message) {
        super("INSUFFICIENT_FUNDS", message, 422);
    }
}
