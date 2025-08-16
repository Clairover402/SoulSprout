package com.future.controller;

import com.future.domain.DTO.SearchDTO;
import com.future.domain.Result;
import com.future.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SearchController {
    @Autowired
    private SearchService searchService;
   @PostMapping("/search")
   public Result search(@RequestBody SearchDTO searchDTO) {
       // 关键词非空校验
       if (searchDTO.getKeyword() == null || searchDTO.getKeyword().trim().isEmpty()) {
           return Result.fail("搜索关键词不能为空");
       }
       return Result.ok(searchService.search(searchDTO));
   }
}
