package com.future.controller;



import com.future.domain.DTO.QuestionnaireDTO;
import com.future.domain.Result;
import com.future.service.IQuestionnaireService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;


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

}
