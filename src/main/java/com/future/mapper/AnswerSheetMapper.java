package com.future.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.future.domain.AnswerSheet;
import com.future.domain.query.AnswerSheetQuery;
import com.future.domain.vo.AnswerSheetVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@Mapper
public interface AnswerSheetMapper extends BaseMapper<AnswerSheet> {

    List<AnswerSheetVO> getByCondition(@Param("query")AnswerSheetQuery query);
    Long countByCondition(@Param("query")AnswerSheetQuery query);

}
