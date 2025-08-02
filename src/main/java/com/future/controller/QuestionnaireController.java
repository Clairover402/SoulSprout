package com.future.controller;


import com.future.domain.DTO.AnswerDetailDTO;
import com.future.domain.DTO.QuestionnaireDTO;
import com.future.domain.Result;
import com.future.domain.query.AnswerSheetQuery;
import com.future.service.IAnswerSheetService;
import com.future.service.IQuestionnaireService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;


@RestController
@RequestMapping("/questionnaire")
@Api(tags = "问卷管理")
public class QuestionnaireController {
    @Resource
    private IQuestionnaireService questionnaireService;
    @Resource
    private IAnswerSheetService answerSheetService;

    @PostMapping("/publish")
    @ApiOperation("发布调查问卷")
    @ResponseBody
   // @PreAuthorize("hasAuthority('psychologist:questionnaire:publish') or hasAuthority('teacher:questionnaire:publish')")
    public Result add(@RequestBody QuestionnaireDTO questionnaire) {
        return questionnaireService.publish(questionnaire);
    }

    @PutMapping("/update/{questionnaireId}")
    @ApiOperation("更新问卷")
    @ResponseBody
   // @PreAuthorize("hasAuthority('psychologist:questionnaire:update') or hasAuthority('teacher:questionnaire:update')")
    public Result update(@RequestBody QuestionnaireDTO questionnaireDTO ,@PathVariable Long questionnaireId) {
        return questionnaireService.updateQuestionnaire(questionnaireDTO,questionnaireId);
    }

    @PostMapping("/judge/{questionnaireId}")
    @ApiOperation("提交问卷，进行评分")
    @ResponseBody
   // @PreAuthorize("hasAuthority('student:questionnaire:judge')")
    public Result judge(@RequestBody List<AnswerDetailDTO> answerList, @PathVariable Long questionnaireId) {
        return questionnaireService.judge(answerList,questionnaireId);
    }

    @GetMapping("/get/{questionnaireId}")
    @ApiOperation("获取问卷信息")
    @ResponseBody
   // @PreAuthorize("hasAuthority('student:health:fill')")
    public Result getQuestionnaire(@PathVariable Long questionnaireId) {
        return questionnaireService.getQuestionnaire(questionnaireId);
    }



    @GetMapping("/getByConditionAndPage")
    @ApiOperation("根据条件分页查询，获取班级健康信息")
    @ResponseBody
    //@PreAuthorize("hasAuthority('student:health:view')")
    public Result getByConditionAndPage(@RequestBody AnswerSheetQuery query) {
        return answerSheetService.getByConditionAndPage(query);
    }

    /**
     *  分页查询，获取问卷信息
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return Result
     */
    @GetMapping("/getByPage")
    @ApiOperation("分页查询，获取问卷信息")
    @ResponseBody
    //@PreAuthorize("hasAuthority('student:health:view')")
    public Result getByPage(Integer pageNum, Integer pageSize) {
        return questionnaireService.getAllQuestionnaireByPage(pageNum, pageSize);
    }



}
