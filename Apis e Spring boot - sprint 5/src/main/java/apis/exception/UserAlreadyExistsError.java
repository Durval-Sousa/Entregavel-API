package apis.exception;

public class UserAlreadyExistsError extends BusinessException {

    public UserAlreadyExistsError(String message) {
        super("USER_ALREADY_EXISTS", message, 409);
    }
}