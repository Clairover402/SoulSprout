package com.future.controller;

import com.future.domain.DTO.RoleDTO;
import com.future.domain.Permission;
import com.future.domain.Role;
import com.future.domain.Result;
import com.future.service.IRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public Result save(@RequestBody RoleDTO roleDTO) {
        return roleService.saveRole(roleDTO);
    }

    @PutMapping
    public Result update(@RequestBody RoleDTO roleDTO) {
        return roleService.updateRole(roleDTO);
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        return roleService.deleteRole(id);
    }
    /**
     * 根据角色 ID 查询该角色拥有的权限列表
     * @param roleId 角色 ID
     * @return 权限列表
     */
    @GetMapping("/{roleId}/permissions")
    public Result getPermissionsByRoleId(@PathVariable Long roleId) {
        List<Permission> permissions = roleService.selectPermissionsByRoleId(roleId);
        return Result.ok(permissions);
    }
    /**
     * 根据用户 ID 查询该用户的角色列表
     * @param userId 用户 ID
     * @return 角色列表
     */
    @GetMapping("/user/{userId}/roles")
    public Result getUserRolesByUserId(@PathVariable Long userId) {
        List<Role> roles = roleService.selectUserRolesByUserId(userId);
        return Result.ok(roles);
    }
}
