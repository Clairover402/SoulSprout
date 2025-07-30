package com.future.service.Impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.future.allUtils.utils.CacheClient;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.*;
import com.future.domain.DTO.AnswerDTO;
import com.future.domain.DTO.OptionDTO;
import com.future.domain.DTO.QuestionDTO;
import com.future.domain.DTO.QuestionnaireDTO;
import com.future.domain.query.AnswerSheetQuery;
import com.future.domain.vo.AnswerSheetVO;
import com.future.domain.vo.QuestionnaireVO;
import com.future.mapper.AnswerSheetMapper;
import com.future.mapper.QuestionnaireMapper;
import com.future.service.IAnswerSheetService;
import com.future.service.IOptionService;
import com.future.service.IQuestionService;
import com.future.service.IQuestionnaireService;

import lombok.extern.slf4j.Slf4j;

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

import static com.future.allUtils.constants.RedisConstants.OPTION_SCORE_KEY;
import static com.future.allUtils.constants.RedisConstants.QUESTIONNAIRE_KEY;

@Service
@Slf4j
public class IQuestionnaireServiceImpl extends ServiceImpl<QuestionnaireMapper, Questionnaire> implements IQuestionnaireService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private IQuestionService questionService;
    @Resource
    private IOptionService optionService;
    @Autowired
    private CacheClient cacheClient;
    @Autowired
    private IAnswerSheetService answerSheetService;
    @Autowired
    private QuestionnaireMapper questionnaireMapper;
    @Autowired
    private AnswerSheetMapper answerSheetMapper;

    /**
     * 发布问卷
     * @param questionnaireDTO问卷信息
     * @return Result
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result publish(QuestionnaireDTO questionnaireDTO) {
        //获取当前登录用户的信息
        // LoginUserDetails currentUser = SecurityUtils.getCurrentUser();

        Questionnaire questionnaire = new Questionnaire();
        BeanUtil.copyProperties(questionnaireDTO, questionnaire);
/*
        questionnaire.setCreatorId(currentUser.getUser().getId());
        questionnaire.setCreatorRole(currentUser.getUser().getRealName());*/
        questionnaire.setCreatorRole("医生");
        questionnaire.setCreatorId(1L);

        try {
            this.save(questionnaire);

            List<QuestionDTO> questions = questionnaireDTO.getQuestions();
            List<Question> questionList = new ArrayList<>();
            List<Option> optionList = new ArrayList<>();

            for (QuestionDTO questionDTO : questions) {
                Question question = new Question();
                BeanUtil.copyProperties(questionDTO, question);
                //  生成问题id
                long questionID = IdUtil.getSnowflakeNextId();
                question.setQuestionnaireId(questionnaire.getId());
                question.setId(questionID);
                //添加到列表中
                questionList.add(question);

                questionDTO.getOptions().forEach(optionDTO -> {
                    Option option = new Option();
                    BeanUtil.copyProperties(optionDTO, option);
                    option.setQuestionId(questionID);
                    optionList.add(option);
                    //缓存选项的分数
                    stringRedisTemplate.opsForZSet()
                            .add(OPTION_SCORE_KEY + questionID,
                                    questionID+""+ optionDTO.getSortOrder(),
                                    optionDTO.getScore());
                });
            }
            //  批量保存问题和选项
            questionService.saveBatch(questionList);
            optionService.saveBatch(optionList);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw e;
        }
        //存入redis缓存
        cacheClient.setWithLogicalExpire(QUESTIONNAIRE_KEY + questionnaire.getId(), questionnaireDTO, 30L, TimeUnit.MINUTES);
        return Result.ok("发布成功");
    }


    @Override
    public Result judge(List<AnswerDTO> answerList, Long questionnaireId) {
        //TODO : 获取当前登录用户的信息

        QuestionnaireVO questionnaire = cacheClient.queryWithLogicalExpire(QUESTIONNAIRE_KEY, questionnaireId, QuestionnaireVO.class,
                id -> questionnaireMapper.selectQuestionnaireById(id), 30L, TimeUnit.MINUTES);
        if(questionnaire == null){
            return Result.fail("问卷不存在");
        }
        //计算得分
        Double total = 0d;
        for(AnswerDTO answerDTO : answerList){
             Double score =   stringRedisTemplate.opsForZSet().score(OPTION_SCORE_KEY + questionnaireId, answerDTO.getQuestionId() + "" + answerDTO.getAnswer());
             total += score;
        }
        //TODO:  给出建议


        //TODO： 保存用户答卷信息并缓存到redis中

        return   Result.ok(total);
    }


    /**
     *  获取问卷信息
     * @param questionnaireId 问卷id
     * @return Result
     */
    public Result getQuestionnaire(Long questionnaireId) {
        QuestionnaireVO questionnaireVO = cacheClient.queryWithLogicalExpire(QUESTIONNAIRE_KEY, questionnaireId, QuestionnaireVO.class, id ->
                questionnaireMapper.selectQuestionnaireById(id), 30L, TimeUnit.MINUTES);
        if(questionnaireVO == null){
            return Result.fail("问卷不存在");
        }
        return Result.ok(questionnaireVO);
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


