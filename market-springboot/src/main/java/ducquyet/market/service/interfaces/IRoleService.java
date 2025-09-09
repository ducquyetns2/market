package ducquyet.market.service.interfaces;

import ducquyet.market.enumerable.RoleType;
import ducquyet.market.entity.Role;

import java.util.Set;

public interface IRoleService {
    Role getRoleByRoleType(RoleType roleType);
    void createRole(RoleType roleType);
    void createRoles(Set<RoleType> roles);
}
