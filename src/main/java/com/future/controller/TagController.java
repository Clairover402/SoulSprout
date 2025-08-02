package com.future.controller;

import com.future.domain.Result;
import com.future.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tag")
public class TagController {
    @Autowired
    private TagService tagService;
    @RequestMapping("/save")
    public Result saveTag(String name) {
        return tagService.saveTag(name);
    }
    @RequestMapping("/select")
    public Long selectTagIdByName(String name) {
        return tagService.selectTagIdByName(name);
    }
}
