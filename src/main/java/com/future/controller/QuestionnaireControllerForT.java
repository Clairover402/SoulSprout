package com.future.controller;


import com.future.domain.DTO.QuestionnaireDTO;
import com.future.domain.Result;
import com.future.domain.vo.QuestionnaireVO;
import com.future.service.IQuestionnaireService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;


@RestController
@RequestMapping("/teacher")
@Api(tags = "教师端问卷管理")
public class QuestionnaireControllerForT {
    @Resource
    private IQuestionnaireService questionnaireService;

    @PostMapping("/publish")
    @ApiOperation("发布调查问卷")

   // @PreAuthorize("hasAuthority('psychologist:questionnaire:publish') or hasAuthority('teacher:questionnaire:publish')")
    public Result add(@RequestBody QuestionnaireDTO questionnaire) {
        return questionnaireService.publish(questionnaire);
    }

    @PutMapping("/update/{questionnaireId}")
    @ApiOperation("更新问卷")

   // @PreAuthorize("hasAuthority('psychologist:questionnaire:update') or hasAuthority('teacher:questionnaire:update')")
    public Result update(@RequestBody QuestionnaireVO questionnaireVO , @PathVariable Long questionnaireId) {
        return questionnaireService.updateQuestionnaire(questionnaireVO,questionnaireId);
    }



    @GetMapping("/get/{questionnaireId}")
    @ApiOperation("获取问卷信息")
   // @PreAuthorize("hasAuthority('student:health:fill')")
    public Result getQuestionnaire(@PathVariable Long questionnaireId) {
        return questionnaireService.getQuestionnaire(questionnaireId);
    }



    @GetMapping("/draft/{pageNum}/{pageSize}/{publishStatus}")
    @ApiOperation("获取草稿")
    public Result draft(@PathVariable("pageNum") Integer pageNum,
                        @PathVariable("pageSize") Integer pageSize,
                        @PathVariable("publishStatus") Integer publishStatus) {
        return questionnaireService.getDraftOrPublish(pageNum,pageSize ,publishStatus);
    }


    @GetMapping("/share")
    @ApiOperation("/生成问卷访问链接")
    public Result share(Long questionnaireId) throws UnsupportedEncodingException {
        return questionnaireService.saveLink(questionnaireId);
    }

    @GetMapping("/getQuestionnaireByLink")
    @ApiOperation("访问问卷")
    public Result getQuestionnaireByLink(String link) throws UnsupportedEncodingException {
        return questionnaireService.getByLink(link);
    }

    @GetMapping("/published/{pageNum}/{pageSize}")
    @ApiOperation("获取已发布的问卷")
    public Result getPublished(@PathVariable Integer pageNum,@PathVariable Integer pageSize) {
        return questionnaireService.getPublished(pageNum,pageSize);
    }

    @GetMapping("/getAverageScore")
    @ApiOperation("获取每个问卷平均得分")
    public Result getAverageScore() {
        return questionnaireService.getAverageScore();
    }



}
