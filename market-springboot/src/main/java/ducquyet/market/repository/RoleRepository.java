package ducquyet.market.repository;

import ducquyet.market.enumerable.RoleType;
import ducquyet.market.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role,Integer> {
    Optional<Role> findByRoleType(RoleType roleType);
}
