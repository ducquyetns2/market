package ducquyet.market.service.interfaces;

public interface ILoginAttemptService {
    void loginSucceeded(String email);
    void loginFailed(String email);
    boolean isBlocked(String email);
}
