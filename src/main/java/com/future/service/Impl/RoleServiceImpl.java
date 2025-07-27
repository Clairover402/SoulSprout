package com.future.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.domain.Role;
import com.future.domain.Result;
import com.future.mapper.RoleMapper;
import com.future.service.IRoleService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements IRoleService {
    @Override
    public Result listRoles() {
        List<Role> roleList = this.list();
        return Result.ok(roleList);
    }

    @Override
    public Result getRoleById(Long id) {
        Role role = this.getById(id);
        return role != null ? Result.ok(role) : Result.fail("未找到该角色");
    }

    @Override
    public Result saveRole(Role role) {
        boolean success = this.save(role);
        return success ? Result.ok("新增角色成功") : Result.fail("新增角色失败");
    }

    @Override
    public Result updateRole(Role role) {
        boolean success = this.updateById(role);
        return success ? Result.ok("更新角色成功") : Result.fail("更新角色失败");
    }

    @Override
    public Result deleteRole(Long id) {
        boolean success = this.removeById(id);
        return success ? Result.ok("删除角色成功") : Result.fail("删除角色失败");
    }
}
