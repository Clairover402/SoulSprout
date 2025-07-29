package com.future.controller;


import com.future.domain.DTO.PsychologicalKnowledgeDTO;
import com.future.domain.Result;
import com.future.service.IPsychologicalKnowledgeService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/knowledge")
public class PsychologicalKnowledgeController {
    @Autowired
    private IPsychologicalKnowledgeService psychologicalKnowledgeService;
    @PostMapping("/publish")
    @ApiOperation("发布心理知识")
    public Result add(PsychologicalKnowledgeDTO knowledge){
        return psychologicalKnowledgeService.saveKnowledge(knowledge);
    }

    @GetMapping("/get/{id}")
    @ApiOperation("获取心理知识")
    public Result get(@PathVariable("id") Long id) {
        return psychologicalKnowledgeService.getKnowledge(id);
    }



}
