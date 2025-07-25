package com.future.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.future.domain.DTO.AnswerDTO;
import com.future.domain.DTO.QuestionnaireDTO;
import com.future.domain.Result;
import com.future.domain.Questionnaire;



public interface IQuestionnaireService extends IService<Questionnaire> {
    Result publish(QuestionnaireDTO questionnaire);


    Result judge(AnswerDTO answer, Long questionnaireId);

    Result getQuestionnaire(Long questionnaireId);

    Result getAllQuestionnaire();
}
