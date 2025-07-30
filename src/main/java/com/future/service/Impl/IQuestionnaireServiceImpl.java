package com.future.service.Impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.future.allUtils.utils.CacheClient;
import com.future.allUtils.utils.JudgeUtil;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.*;
import com.future.domain.DTO.AnswerDTO;
import com.future.domain.DTO.QuestionDTO;
import com.future.domain.DTO.QuestionnaireDTO;
import com.future.domain.vo.AnswerSheetVO;
import com.future.domain.vo.QuestionnaireVO;
import com.future.mapper.AnswerSheetMapper;
import com.future.mapper.AnswerDetailMapper;
import com.future.mapper.QuestionnaireMapper;
import com.future.mapper.UserMapper;
import com.future.service.*;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.future.allUtils.constants.RedisConstants.*;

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
    private IAnswerDetailService answerDetailService;
    @Autowired
    private JudgeUtil judgeUtil;
    @Autowired
    private UserMapper userMapper;

    /**
     * 发布问卷
     * @param questionnaireDTO问卷信息
     * @return Result
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result publish(QuestionnaireDTO questionnaireDTO) {
        //获取当前登录用户的信息
        LoginUserDetails currentUser = SecurityUtils.getCurrentUser();
        if(currentUser == null) {
            return Result.fail("请先登录");
        }
        //获取用户角色
        String role = "教师";

        Questionnaire questionnaire = new Questionnaire();
        BeanUtil.copyProperties(questionnaireDTO, questionnaire);

        questionnaire.setCreatorId(currentUser.getUser().getId());
        questionnaire.setCreatorRole(role);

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

    /**
     *   提交问卷，进行评分和建议
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result judge(List<AnswerDTO> answerList, Long questionnaireId) {
        //获取当前用户的id
        Long currentUserId = SecurityUtils.getCurrentUserId();
        //redis 缓存答卷的key
        String key = ANSWER_SHEET_KEY + questionnaireId + "" + currentUserId;
        //获取当前的答卷信息
        QuestionnaireVO questionnaire = cacheClient.queryWithLogicalExpire(QUESTIONNAIRE_KEY, questionnaireId, QuestionnaireVO.class,
                id -> questionnaireMapper.selectQuestionnaireById(id), 30L, TimeUnit.MINUTES);
        if(questionnaire == null){
            return Result.fail("问卷获取错误，可能是参数传递错误");
        }
        //计算得分
        Double total = 0d;
        for(AnswerDTO answerDTO : answerList){
            String answer = answerDTO.getSortOrder();
            String[] split = answer.trim().split(",");
            for(String option : split){
                Double score =   stringRedisTemplate.opsForZSet().score(OPTION_SCORE_KEY + questionnaireId, answerDTO.getQuestionId() + "" + option);
                total += score;
            }
        }
        //存入answerSheet
        AnswerSheet answerSheet = new AnswerSheet();
        boolean save = answerSheetService.save(
                answerSheet
                        .setQuestionnaireId(questionnaireId)
                        .setSuggestion(judgeUtil.judgeSuggestion(total.intValue()))
                        .setCompletedTime(LocalDateTime.now())
                        .setTotalScore(total.intValue())
                        .setUserId(currentUserId)
        );
        if(save){

            //保存做过的问卷的id
            stringRedisTemplate.opsForSet().add(USER_QUESTIONNAIRE_KEY + currentUserId, String.valueOf(questionnaireId));
            //保存答卷到redis中
            cacheClient.setWithLogicalExpire(key, answerSheet, 30L, TimeUnit.DAYS);
            //保存答案详情数据库中
            List<AnswerDetail> answerDetails = answerList.stream().map(answerDTO -> {
                AnswerDetail answerDetail = new AnswerDetail();
                BeanUtil.copyProperties(answerDTO, answerDetail);
                answerDetail.setAnswerSheetId(answerSheet.getId());
                return answerDetail;
            }).collect(Collectors.toList());
            //  批量保存答案详情
            boolean b = answerDetailService.saveBatch(answerDetails);
            if(b){
                return Result.ok("提交成功");
            }
            return Result.fail("提交失败");
        }
        return Result.fail("提交失败");
    }


    /**
     *  获取问卷信息
     * @param questionnaireId 问卷id
     * @return Result
     */
    public Result getQuestionnaire(Long questionnaireId) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        String key = ANSWER_SHEET_KEY + questionnaireId+ "" + currentUserId;
        //  检查问卷是否填写过
        String jsonStr = stringRedisTemplate.opsForValue().get(key);
        if(jsonStr != null){
            return Result.fail("已填写");
        }
        //  从缓存中查询问卷信息
        QuestionnaireVO questionnaireVO = cacheClient.queryWithLogicalExpire(QUESTIONNAIRE_KEY, questionnaireId, QuestionnaireVO.class, id ->
                questionnaireMapper.selectQuestionnaireById(id), 30L, TimeUnit.MINUTES);
        if(questionnaireVO == null){
            return Result.fail("问卷不存在");
        }
        return Result.ok(questionnaireVO);
    }

    @Override
    public Result getAllQuestionnaire() {
        // 获取当前登录用户信息
        Long currentUserId = SecurityUtils.getCurrentUserId();
        //查询所有做过的问卷的id
        Set<String> questionnaireIds = stringRedisTemplate.opsForSet().members(USER_QUESTIONNAIRE_KEY + currentUserId);
        LambdaQueryWrapper<AnswerSheet> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AnswerSheet::getUserId, currentUserId);

        List<AnswerSheet> answerSheets = answerSheetService.list(queryWrapper);

        List<Questionnaire> questionnaires = new ArrayList<>();

        Result result = Result.ok(questionnaires);
        Integer totalCoun = questionnaires.size();
        result.setTotal(Long.valueOf(totalCoun));
       return result;
    }




}


