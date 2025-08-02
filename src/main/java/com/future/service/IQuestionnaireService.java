package com.future.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.future.domain.DTO.AnswerDetailDTO;
import com.future.domain.DTO.QuestionnaireDTO;
import com.future.domain.Result;
import com.future.domain.Questionnaire;
import org.springframework.stereotype.Service;

import java.util.List;


public interface IQuestionnaireService extends IService<Questionnaire> {
    Result publish(QuestionnaireDTO questionnaire);

    Result updateQuestionnaire(QuestionnaireDTO questionnaireDTO, Long questionnaireId);

    Result judge(List<AnswerDetailDTO> answerList, Long questionnaireId);

    Result getQuestionnaire(Long questionnaireId);


    Result getAllQuestionnaireByPage(Integer pageNum ,Integer pageSize);


    Result getHealthDetail(Integer pageNum ,Integer pageSize);

    Result getAverageScore();
    Result saveLink(Long id);


    Result getByLink(String link);

}
