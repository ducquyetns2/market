package ducquyet.market.exception;

public class ExistedEmailException extends RuntimeException {
    public ExistedEmailException(String message) {
        super(message);
    }
}
