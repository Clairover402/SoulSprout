package com.future.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.future.domain.DTO.QuestionnaireDTO;
import com.future.domain.Questionnaire;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;


@Mapper
public interface QuestionnaireMapper extends BaseMapper<Questionnaire> {
   QuestionnaireDTO selectQuestionnaireById(@Param("questionnaire_id") Long id);

}
