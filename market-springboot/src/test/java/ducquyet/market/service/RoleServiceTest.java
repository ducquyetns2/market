package ducquyet.market.service;

import ducquyet.market.entity.Role;
import ducquyet.market.enumerable.RoleType;
import ducquyet.market.exception.NotFoundException;
import ducquyet.market.repository.RoleRepository;
import ducquyet.market.service.implement.RoleService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RoleServiceTest {
    @InjectMocks
    RoleService roleService;
    @Mock
    RoleRepository roleRepository;

    @Test
    void testGetRoleByRoleType_shouldThrowNotFoundException() {
        RoleType roleType = RoleType.USER;
        Mockito.when(roleRepository.findByRoleType(roleType)).thenReturn(Optional.empty());
        NotFoundException exception = assertThrows(NotFoundException.class, () -> {
            roleService.getRoleByRoleType(roleType);
        });
        assertEquals(roleType.name() + " not found", exception.getMessage());
        verify(roleRepository, times(1)).findByRoleType(roleType);
    }

    @Test
    void testGetRoleByRoleType_shouldReturnRole() {
        RoleType roleType = RoleType.USER;
        Role expectedRole = Role.builder()
                .roleType(roleType)
                .build();
        Mockito.when(roleRepository.findByRoleType(roleType)).thenReturn(Optional.of(expectedRole));
        Role actualRole = roleService.getRoleByRoleType(roleType);
        assertEquals(expectedRole, actualRole);
        verify(roleRepository, times(1)).findByRoleType(roleType);
    }

    @Test
    void testCreateRole_shouldSaveRole() {
        RoleType roleType = RoleType.ADMIN;
        ArgumentCaptor<Role> captor = ArgumentCaptor.forClass(Role.class);
        roleService.createRole(roleType);
        verify(roleRepository, times(1)).save(captor.capture());
        Role savedRole=captor.getValue();
        assertEquals(roleType,savedRole.getRoleType());
    }
    @Test
    void testCreateRoles_shouldDoNothing_whenEmptySet() {
        roleService.createRoles(Collections.EMPTY_SET);
        verify(roleRepository,never()).saveAll(any());
    }
    @Test
    void testCreateRoles_shouldSaveALlRoleTypes() {
        Set<RoleType> roleTypes=Set.of(RoleType.USER,RoleType.ADMIN);
        roleService.createRoles(roleTypes);
        ArgumentCaptor<Set<Role>> roleCaptor=ArgumentCaptor.forClass(Set.class);
        verify(roleRepository,times(1)).saveAll(roleCaptor.capture());
        Set<Role> roles=roleCaptor.getValue();
        assertEquals(2,roles.size());
        assertTrue(roles.stream().anyMatch(role -> role.getRoleType()== RoleType.USER));
        assertTrue(roles.stream().anyMatch(role -> role.getRoleType()==RoleType.ADMIN));
    }
}
