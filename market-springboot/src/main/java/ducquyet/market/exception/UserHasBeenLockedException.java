package ducquyet.market.exception;

public class UserHasBeenLockedException extends RuntimeException{
    public UserHasBeenLockedException(String message) {
        super(message);
    }

}
