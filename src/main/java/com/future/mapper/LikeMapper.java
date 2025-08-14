package com.future.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.future.domain.Like;
import com.future.domain.vo.LikeTargetVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LikeMapper extends BaseMapper<Like> {
    Page<LikeTargetVO> selectLikeArticleList(Page<LikeTargetVO> page, @Param("userId") Long userId);

    Page<LikeTargetVO> selectLikeMediaResourceList(Page<LikeTargetVO> page,@Param("userId") Long userId);
}
