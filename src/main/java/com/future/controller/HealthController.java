package com.future.controller;


import com.future.domain.Result;
import com.future.service.IAnswerSheetService;
import com.future.service.IQuestionnaireService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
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
    @ApiOperation("每个学生的历史问卷得分")
    public Result getHealthDetail(@PathVariable Integer pageNum,@PathVariable Integer pageSize) {
        return answerSheetService.getMyHistoryScore(pageNum,pageSize);
    }

    @GetMapping("/suggestion/{pageNum}/{pageSize}")
    @ApiOperation("重点关注学生")
    public Result getNotedStudent(@PathVariable("pageNum") Integer pageNum,
                                @PathVariable("pageSize")Integer pageSize) {
        return answerSheetService.getNoted(pageNum,pageSize);
    }

    @GetMapping("/average")
    @ApiOperation("获取每天的平均分数")
    public Result getAverageScore() {
        return questionnaireService.getAverageScore();
    }

    @GetMapping("/everyAverage/{pageNum}/{pageSize}")
    @ApiOperation("获取每个问卷的平均分数")
    public Result getEveryAverage(@PathVariable Integer pageNum,@PathVariable Integer pageSize) {
        return   answerSheetService.getEveryAverage(pageNum,pageSize);
    }

    @GetMapping("/page/{pageNum}/{pageSize}")
    @ApiOperation("学生健康情况表")
    public Result getPage(@PathVariable("pageNum") Integer pageNum,
                          @PathVariable("pageSize") Integer pageSize,
                          @RequestParam(required = false) String realName) {
        return answerSheetService.getHealthTable(pageNum,pageSize,realName);
    }

    @GetMapping("/getS/{pageNum}/{pageSize}")
    @ApiOperation("获取建议")
    public Result getSuggestion(@PathVariable("pageNum") Long pageNum,
                                @PathVariable("pageSize")Long pageSize) {
        return answerSheetService.getSuggestion(pageNum,pageSize);
    }








}
