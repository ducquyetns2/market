package ducquyet.market.service.interfaces;

public interface IRateLimitService {
    boolean isAllowed(String ip);
    void increaseRequestTimes(String ip);
}
