package com.future.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.domain.Permission;
import com.future.domain.Result;
import com.future.mapper.PermissionMapper;
import com.future.service.IPermissionService;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements IPermissionService {

    @Override
    public Result listPermissions() {
        List<Permission> permissionList = this.list();
        return Result.ok(permissionList);
    }

    @Override
    public Result getPermissionById(Long id) {
        Permission permission = this.getById(id);
        return permission != null ? Result.ok(permission) : Result.fail("未找到该权限");
    }

    @Override
    public Result savePermission(Permission permission) {
        boolean success = this.save(permission);
        return success ? Result.ok("新增权限成功") : Result.fail("新增权限失败");
    }

    @Override
    public Result updatePermission(Permission permission) {
        boolean success = this.updateById(permission);
        return success ? Result.ok("更新权限成功") : Result.fail("更新权限失败");
    }

    @Override
    public Result deletePermission(Long id) {
        boolean success = this.removeById(id);
        return success ? Result.ok("删除权限成功") : Result.fail("删除权限失败");
    }

    @Override
    public Result pagePermissions(Integer pageNum, Integer pageSize) {
        IPage<Permission> page = new Page<>(pageNum, pageSize);
        IPage<Permission> permissionPage = this.page(page);
        return Result.ok(permissionPage);
    }

    @Override
    public Result searchPermissions(String permissionName) {
        LambdaQueryWrapper<Permission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(Permission::getPermission_name, permissionName);
        List<Permission> permissionList = this.list(queryWrapper);
        return Result.ok(permissionList);
    }
}


