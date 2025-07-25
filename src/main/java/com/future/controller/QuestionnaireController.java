package com.future.controller;



import com.future.domain.DTO.AnswerDTO;
import com.future.domain.DTO.QuestionnaireDTO;
import com.future.domain.Result;
import com.future.service.IQuestionnaireService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;


@RestController
@RequestMapping("/questionnaire")
@Api(tags = "问卷管理")
public class QuestionnaireController {
    @Resource
    private IQuestionnaireService questionnaireService;

    @PostMapping("/submit")
    @ApiOperation("发布调查问卷")
    @ResponseBody
    public Result submit(@RequestBody QuestionnaireDTO questionnaire) {
        return questionnaireService.publish(questionnaire);
    }
    /**
     *  提交问卷，进行评分
     * @param answerDTO , questionnaireId
     * @return
     */
    @PostMapping("/judge/{questionnaireId}")
    @ApiOperation("提交问卷，进行评分")
    @ResponseBody
    public Result judge(@RequestBody AnswerDTO answerDTO, @PathVariable Long questionnaireId) {
        return questionnaireService.judge(answerDTO,questionnaireId);
    }

    @GetMapping("/get/{questionnaireId}")
    @ApiOperation("获取问卷信息")
    @ResponseBody
    public Result getQuestionnaire(@PathVariable Long questionnaireId) {
        return questionnaireService.getQuestionnaire(questionnaireId);
    }
    /**
     *  学生：
     *   看自己做过的所有问卷
     * @return Result
     */
    @GetMapping("/getAll/{userId}")
    @ApiOperation("获取所有问卷信息")
    @ResponseBody
    public Result getAllQuestionnaire() {
        return questionnaireService.getAllQuestionnaire();
    }



}
