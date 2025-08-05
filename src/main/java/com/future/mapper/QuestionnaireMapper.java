package com.future.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.future.domain.Questionnaire;
import com.future.domain.vo.PageQuestionnaireVOForS;
import com.future.domain.vo.PageQuestionnaireVoForT;
import com.future.domain.vo.QuestionnaireVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;


@Mapper
public interface QuestionnaireMapper extends BaseMapper<Questionnaire> {
   QuestionnaireVO selectQuestionnaireById(@Param("questionnaire_id") Long id);

   List<PageQuestionnaireVOForS> getByPage(Map<String,Object> map);
   Long count(Map<String,Object> map);

   List<PageQuestionnaireVoForT> selectQuestionnaireVoForT(Map<String,Object> map);




}
