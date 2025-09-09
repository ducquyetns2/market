package ducquyet.market.controller;

import ducquyet.market.enumerable.RoleType;
import ducquyet.market.service.implement.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
public class RoleController {
    private final RoleService roleService;
    @PostMapping
    ResponseEntity<String> createRole(RoleType roleType) {
        roleService.createRole(roleType);
        return ResponseEntity.ok("create role: "+ roleType.name() +" success");
    }
}
