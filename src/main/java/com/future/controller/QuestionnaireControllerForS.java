package com.future.controller;


import com.future.domain.DTO.AnswerDetailDTO;
import com.future.domain.Result;
import com.future.service.IQuestionnaireService;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/student")
public class QuestionnaireControllerForS {

    @Resource
    private IQuestionnaireService questionnaireService;

    @PostMapping("/judge/{questionnaireId}")
    @ApiOperation("提交问卷，进行评分")

    // @PreAuthorize("hasAuthority('student:questionnaire:judge')")
    public Result judge(@RequestBody List<AnswerDetailDTO> answerList, @PathVariable Long questionnaireId) {
        return questionnaireService.judge(answerList,questionnaireId);
    }


    /**
     *  分页查询，获取问卷信息
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @return Result
     */
    @GetMapping("/getByPage")
    @ApiOperation("分页查询，获取没有填写过的符合要求的问卷信息")
    //@PreAuthorize("hasAuthority('student:health:view')")
    public Result getByPage(Integer pageNum, Integer pageSize) {
        return questionnaireService.getAllQuestionnaireByPage(pageNum, pageSize);
    }
}
