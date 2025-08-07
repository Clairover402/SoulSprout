package com.future.controller;

import com.future.allUtils.constants.PermissionConstants;
import com.future.domain.Result;
import com.future.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
    @RequestMapping("/selectIds")
    public List<Long> selectTagIdsByNames(@RequestParam List<String> tagNames) {
        return tagService.selectTagIdsByNames(tagNames);
    }
    @GetMapping("/selectByPage")
    public Result selectByPage(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize) {
        return tagService.selectByPage(pageNum, pageSize);
    }
}
