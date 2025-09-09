package ducquyet.market.configuration;

import ducquyet.market.enumerable.RoleType;
import ducquyet.market.service.implement.RoleService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class InitDatabaseData {
    private final RoleService roleService;
    @PostConstruct
    public void initRole() {
        roleService.createRoles(Set.of(RoleType.USER,RoleType.ADMIN));
    }
}
