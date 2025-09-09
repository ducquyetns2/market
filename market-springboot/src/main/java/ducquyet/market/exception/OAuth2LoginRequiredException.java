package ducquyet.market.exception;

public class OAuth2LoginRequiredException extends RuntimeException {
    public OAuth2LoginRequiredException(String message) {
        super(message);
    }
}
