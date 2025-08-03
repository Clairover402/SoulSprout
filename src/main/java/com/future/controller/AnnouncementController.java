package com.future.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.future.allUtils.constants.PermissionConstants;
import com.future.domain.Announcement;

import com.future.domain.Article;
import com.future.domain.DTO.AnnouncementDTO;
import com.future.domain.Result;
import com.future.service.AnnouncementService;

import com.future.allUtils.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/Announcement")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @PostMapping("/publish")
    // 临时添加管理员角色直接放行（测试用，生产环境需删除）
    @PreAuthorize("hasAnyAuthority('" + PermissionConstants.ADMIN_ANNOUNCEMENT_PUBLISH + "') or hasRole('ADMIN')")
    public Result publishAnnouncement(@RequestBody AnnouncementDTO announcementDTO) {
        Long userId = SecurityUtils.getCurrentUserId();
        return announcementService.publishAnnouncement(announcementDTO);
    }

    @PostMapping("/get")
    public Result getAnnouncements(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        IPage<Announcement> page = new Page<>(pageNum, pageSize);
        return announcementService.getAnnouncements(page);
    }
    @PostMapping("/getById")
    public Result getAnnouncementById(Long id) {
        return announcementService.getAnnouncementById(id);
    }
    @PostMapping("/getByName")
    public Result getAnnouncementsByName(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam String name) {
        IPage<Announcement> page = new Page<>(pageNum, pageSize);
        return announcementService.getAnnouncementsByName(page, name);
    }
}
