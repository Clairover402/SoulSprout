package com.future.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.future.domain.Questionnaire;
import com.future.domain.vo.PageQuestionnaireVO;
import com.future.domain.vo.QuestionnaireVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@Mapper
public interface QuestionnaireMapper extends BaseMapper<Questionnaire> {
   QuestionnaireVO selectQuestionnaireById(@Param("questionnaire_id") Long id);

   List<PageQuestionnaireVO> getByPage(@Param("start_index") Integer startIndex, @Param("page_size") Integer pageSize,@Param("class_name") String className);
   Long count(@Param("class_name") String className);



}
