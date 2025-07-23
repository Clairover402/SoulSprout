package com.future.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.future.allUtils.utils.Result;
import com.future.domain.DTO.QuestionnaireDTO;
import com.future.domain.entity.Questionnaire;



public interface IQuestionnaireService extends IService<Questionnaire> {
    Result publish(QuestionnaireDTO questionnaire);


}
