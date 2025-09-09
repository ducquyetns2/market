package ducquyet.market.repository;

import ducquyet.market.entity.UserOAuth;
import ducquyet.market.enumerable.AuthenticationProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserOAuthRepository extends JpaRepository<UserOAuth,Long> {
    Optional<UserOAuth> findByProviderAndProviderId(AuthenticationProvider provider,String providerId);
    boolean existsByUser_IdAndProvider(long id, AuthenticationProvider provider);
}