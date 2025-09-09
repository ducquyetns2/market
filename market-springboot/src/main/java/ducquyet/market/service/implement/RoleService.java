package ducquyet.market.service.implement;

import ducquyet.market.enumerable.RoleType;
import ducquyet.market.exception.NotFoundException;
import ducquyet.market.entity.Role;
import ducquyet.market.repository.RoleRepository;
import ducquyet.market.service.interfaces.IRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleService implements IRoleService {
    private final RoleRepository roleRepository;

    @Override
    @Cacheable(value="roles",key="#roleType.name()")
    public Role getRoleByRoleType(RoleType roleType) {
        return roleRepository.findByRoleType(roleType)
                .orElseThrow(() -> new NotFoundException(roleType.name() + " not found"));
    }

    @Override
    public void createRole(RoleType roleType) {
        Role role = new Role(roleType);
        roleRepository.save(role);
    }

    @Override
    public void createRoles(Set<RoleType> roleTypes) {
        if (!roleTypes.isEmpty()) {
            Set<Role> roles = roleTypes.stream()
                    .map(Role::new)
                    .collect(Collectors.toSet());
            roleRepository.saveAll(roles);
        }
    }
}
