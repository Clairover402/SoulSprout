package com.future.controller;


import com.future.domain.Result;
import com.future.service.IAnswerSheetService;
import com.future.service.IQuestionnaireService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/health")
@Api(tags = "健康详情")
public class HealthController {
    @Autowired
    private IQuestionnaireService questionnaireService;
    @Autowired
    private IAnswerSheetService answerSheetService;
    @GetMapping("/detail/{pageNum}/{pageSize}")
    public Result getHealthDetail(@PathVariable Integer pageNum,@PathVariable Integer pageSize) {
        return questionnaireService.getHealthDetail(pageNum,pageSize);
    }

    @GetMapping("/average")
    @ApiOperation("获取所有学生的平均分数")
    public Result getAverageScore() {
        return questionnaireService.getAverageScore();
    }

    @GetMapping("/everyAverage/{pageNum}/{pageSize}")
    @ApiOperation("获取所有学生的每个问卷的平均分数")
    public Result getEveryAverage(@PathVariable Integer pageNum,@PathVariable Integer pageSize) {
        return   answerSheetService.getEveryAverage(pageNum,pageSize);
    }

    @GetMapping("/studentsHealth/{pageNum}/{pageSize}")
    @ApiOperation("学生健康情况表")
    public Result getStudentHealth(@PathVariable("pageNum")Integer pageNum,
                                   @PathVariable("pageSize")Integer pageSize,
                                   @RequestParam(required = false) String realName){
        return answerSheetService.getHealthDetail(pageNum,pageSize,realName);
    }





}
