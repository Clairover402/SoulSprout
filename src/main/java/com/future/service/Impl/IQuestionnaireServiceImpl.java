package com.future.service.Impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.allUtils.utils.Result;
import com.future.domain.DTO.QuestionnaireDTO;
import com.future.domain.entity.Questionnaire;
import com.future.mapper.QuestionMapper;
import com.future.mapper.QuestionnaireMapper;
import com.future.service.IQuestionService;
import com.future.service.IQuestionnaireService;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;


public class IQuestionnaireServiceImpl extends ServiceImpl<QuestionnaireMapper, Questionnaire> implements IQuestionnaireService {

    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private IQuestionService questionService;
    /**
     * 发布问卷
     * @param questionnaire 问卷信息
     * @return
     *
     */
    @Override
    @Transactional
    public Result publish(QuestionnaireDTO questionnaire) {
        Questionnaire quest = questionnaire.getQuestionnaire();
        questionnaire.getQuestions().forEach(question -> {
            question.setQuestionnaireId(quest.getId());
            question.setCreateTime(LocalDateTime.now());
        });
        try {
            this.save(quest);
            questionService.saveBatch(questionnaire.getQuestions());
        } catch (Exception e) {
            return Result.error("创建失败");
        }
        return Result.ok("创建成功");
    }
}
