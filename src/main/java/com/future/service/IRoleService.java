package com.future.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.future.domain.Role;
import com.future.domain.Result;

public interface IRoleService extends IService<Role> {
    Result listRoles();
    Result getRoleById(Long id);
    Result saveRole(Role role);
    Result updateRole(Role role);
    Result deleteRole(Long id);
}
