package com.future.mapper;

import com.future.domain.HealthDetail;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface HealthDetailMapper extends BaseMapper<HealthDetail> {
    List<HealthDetail> getBySocre(@Param("start_index") Integer startIndex,@Param("page_size") Integer pageSize);
}
