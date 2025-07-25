package com.future.service.Impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.allUtils.utils.CacheClient;
import com.future.domain.*;
import com.future.domain.DTO.AnswerDTO;
import com.future.domain.DTO.OptionDTO;
import com.future.domain.DTO.QuestionDTO;
import com.future.domain.DTO.QuestionnaireDTO;
import com.future.mapper.QuestionnaireMapper;
import com.future.service.IAnswerSheetService;
import com.future.service.IOptionService;
import com.future.service.IQuestionService;
import com.future.service.IQuestionnaireService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.future.allUtils.constants.RedisConstants.QUESTIONNAIRE_KEY;

@Service
public class IQuestionnaireServiceImpl extends ServiceImpl<QuestionnaireMapper, Questionnaire> implements IQuestionnaireService {

    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private IQuestionService questionService;
    @Resource
    private IOptionService optionService;
    @Autowired
    private CacheClient cacheClient;

    @Autowired
    private IAnswerSheetService answerSheetService;
    /**
     * 发布问卷
     * @param questionnaire 问卷信息
     * @return Result
     */
    @Override
    @Transactional
    public Result publish(QuestionnaireDTO questionnaireDTO) {
        //TODO :获取当前登录用户信息

        Questionnaire questionnaire = new Questionnaire();
        BeanUtil.copyProperties(questionnaireDTO, questionnaire);
        //TODO: 问卷发布者id和角色
        questionnaire.setCreatorId(1l);
        questionnaire.setCreatorRole("教师");
        try {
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
        //存入redis缓存
        cacheClient.setWithLogicalExpire(QUESTIONNAIRE_KEY + questionnaire.getId(), questionnaireDTO, 30L, TimeUnit.MINUTES);
        return Result.ok();
    }

    @Override
    public Result judge(AnswerDTO answer, Long questionnaireId) {
        //1.获取当前问卷的id
        Questionnaire questionnaire = new Questionnaire();
        String json = stringRedisTemplate.opsForValue().get(QUESTIONNAIRE_KEY + "questionnaireId");
        questionnaire = JSONUtil.toBean(json, Questionnaire.class);
        if (questionnaire == null) {
             questionnaire = getById(questionnaireId);
            if (questionnaire == null) {
                return Result.fail("问卷不存在");
            }
        }

        //2.获取当前问卷的所有问题
        LambdaQueryWrapper<Question> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Question::getQuestionnaireId, questionnaireId);
        List<Question> questions = questionService.list(queryWrapper);
        //题目id和想项的id
        return null;
    }


    /**
     *  获取问卷信息
     * @param questionnaireId 问卷id
     * @return Result
     */
    public Result getQuestionnaire(Long questionnaireId) {
        // 从缓存中查询问卷信息
        Questionnaire questionnaire = cacheClient.queryWithLogicalExpire(QUESTIONNAIRE_KEY, questionnaireId, Questionnaire.class,
                id -> this.getById(id), 30L, TimeUnit.MINUTES);
        if(questionnaire == null){
            return Result.fail("问卷不存在");
        }
        // 问题信息
        LambdaQueryWrapper<Question> questionQueryWrapper = new LambdaQueryWrapper<>();
        questionQueryWrapper.eq(Question::getQuestionnaireId, questionnaireId).orderByAsc(Question::getSortOrder);
        List<Question> questions = questionService.list(questionQueryWrapper);
       // 选项信息
        List<QuestionDTO> qu =  new ArrayList<>();

        questions.forEach(question -> {
            LambdaQueryWrapper<Option> optionQueryWrapper = new LambdaQueryWrapper<>();
            optionQueryWrapper.eq(Option::getQuestionId, question.getId()).orderByAsc(Option::getSortOrder);
            List<Option> options = optionService.list(optionQueryWrapper);
            QuestionDTO questionDTO = new QuestionDTO();
            BeanUtil.copyProperties(question, questionDTO);
            List<OptionDTO> optionDTOS = new ArrayList<>();
            options.forEach(option -> {
                OptionDTO optionDTO = new OptionDTO();
                BeanUtil.copyProperties(option, optionDTO);
                optionDTOS.add(optionDTO);
            });
            questionDTO.setOptions(optionDTOS);
            qu.add(questionDTO);
        });
        QuestionnaireDTO questionnaireDTO = new QuestionnaireDTO();
        BeanUtil.copyProperties(questionnaire, questionnaireDTO);
        questionnaireDTO.setQuestions(qu);
        // 将问卷信息存入缓存
        cacheClient.setWithLogicalExpire(QUESTIONNAIRE_KEY + questionnaireId, questionnaireDTO, 30L, TimeUnit.MINUTES);
        return Result.ok(questionnaireDTO);
    }

    @Override
    public Result getAllQuestionnaire() {
        //TODO : 获取当前登录用户信息

        //查询所有做过的问卷的id
        LambdaQueryWrapper<AnswerSheet> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AnswerSheet::getUserId, 1l);
        List<AnswerSheet> answerSheets = answerSheetService.list(queryWrapper);
        List<Long> questionnaireIds = answerSheets.stream().map(AnswerSheet::getQuestionnaireId).collect(Collectors.toList());
        List<Questionnaire> questionnaires = new ArrayList<>();
        questionnaireIds.forEach(questionnaireId -> {
            //从缓存中查询问卷信息
            Questionnaire questionnaire = cacheClient.queryWithLogicalExpire(QUESTIONNAIRE_KEY, questionnaireId, Questionnaire.class,
                    id -> this.getById(id), 30L, TimeUnit.MINUTES);
            if(questionnaire == null){
                throw new RuntimeException("问卷不存在");
            }
            questionnaires.add(questionnaire);
        });
        Result result = Result.ok(questionnaires);
        Integer totalCoun = questionnaires.size();
        result.setTotal(Long.valueOf(totalCoun));
       return result;
    }
}


