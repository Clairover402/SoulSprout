package com.future.controller;



import com.future.allUtils.utils.Result;
import com.future.domain.DTO.QuestionnaireDTO;
import com.future.domain.entity.Questionnaire;
import com.future.service.IQuestionnaireService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;


@RestController
@RequestMapping("/questionnaire")
public class QuestionnaireController {
    @Resource
    private IQuestionnaireService questionnaireService;

    @PutMapping("/submit")
    @ResponseBody
    public Result submit(@RequestBody QuestionnaireDTO questionnaire) {
        return questionnaireService.publish(questionnaire);
    }

}
