package com.future.service.Impl;


import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.domain.DTO.QuestionDTO;
import com.future.domain.DTO.QuestionnaireDTO;
import com.future.domain.Option;
import com.future.domain.Question;
import com.future.domain.Result;
import com.future.domain.Questionnaire;
import com.future.mapper.QuestionnaireMapper;
import com.future.service.IOptionService;
import com.future.service.IQuestionService;
import com.future.service.IQuestionnaireService;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class IQuestionnaireServiceImpl extends ServiceImpl<QuestionnaireMapper, Questionnaire> implements IQuestionnaireService {

    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private IQuestionService questionService;
    @Resource
    private IOptionService optionService;
    /**
     * 发布问卷
     * @param questionnaire 问卷信息
     * @return
     *
     */
    @Override
    @Transactional
    public Result publish(QuestionnaireDTO questionnaireDTO) {
        Questionnaire questionnaire = new Questionnaire();
        BeanUtil.copyProperties(questionnaireDTO, questionnaire);
        //TODO: 问卷发布者id和角色
        questionnaire.setCreatorId(1l);
        questionnaire.setCreatorRole("教师");
        try {
            //TODO : 发布问卷并获取问卷id
            this.save(questionnaire);
            List<QuestionDTO> questions = questionnaireDTO.getQuestions();
            for (QuestionDTO questionDTO : questions) {
                Question question = new Question();
                BeanUtil.copyProperties(questionDTO, question);
                question.setQuestionnaireId(questionnaire.getId());
                questionService.save(question);
                questionDTO.getOptions().forEach(optionDTO -> {
                    Option option = new Option();
                    BeanUtil.copyProperties(optionDTO, option);
                    option.setQuestionId(question.getId());
                    optionService.save(option);
                });
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return Result.fail("发布失败");
        }
        return Result.ok();
    }
}
