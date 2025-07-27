package com.future.controller;

import com.future.domain.Role;
import com.future.domain.Result;
import com.future.service.IRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/role")
public class RoleController {
    @Autowired
    private IRoleService roleService;

    @GetMapping("/list")
    public Result list() {
        return roleService.listRoles();
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return roleService.getRoleById(id);
    }

    @PostMapping
    public Result save(@RequestBody Role role) {
        return roleService.saveRole(role);
    }

    @PutMapping
    public Result update(@RequestBody Role role) {
        return roleService.updateRole(role);
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        return roleService.deleteRole(id);
    }
}
