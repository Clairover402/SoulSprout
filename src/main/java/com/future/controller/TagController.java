package com.future.controller;

import com.future.allUtils.constants.PermissionConstants;
import com.future.domain.Result;
import com.future.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tag")
public class TagController {
    @Autowired
    private TagService tagService;
    @RequestMapping("/save")
    @PreAuthorize("hasAnyAuthority('" +PermissionConstants.ROLE_TEACHER + "', '" + PermissionConstants.ROLE_PSYCHOLOGIST + "', '" + PermissionConstants.ROLE_ADMIN + "')")
    public Result saveTag(String name) {
        return tagService.saveTag(name);
    }
    @RequestMapping("/select")
    public Long selectTagIdByName(String name) {
        return tagService.selectTagIdByName(name);
    }
}
