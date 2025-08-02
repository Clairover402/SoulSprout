package com.future.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.future.domain.DTO.AnswerDTO;
import com.future.domain.DTO.QuestionnaireDTO;
import com.future.domain.Result;
import com.future.domain.Questionnaire;
import com.future.domain.query.AnswerSheetQuery;

import javax.management.Query;
import java.util.List;


public interface IQuestionnaireService extends IService<Questionnaire> {
    Result publish(QuestionnaireDTO questionnaire);


    Result judge(List<AnswerDTO> answerList, Long questionnaireId);

    Result getQuestionnaire(Long questionnaireId);

    Result getAllQuestionnaire();


    Result getAllQuestionnaireByPage(Integer pageNum ,Integer pageSize);


    Result getHealthDetail(Integer pageNum ,Integer pageSize);

    Result getAverageScore();




}
