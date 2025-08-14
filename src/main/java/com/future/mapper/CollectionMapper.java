package com.future.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.future.domain.Collection;
import com.future.domain.vo.CollectionTargetVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CollectionMapper extends BaseMapper<Collection> {
    /**
     * 分页查询用户收藏的文章列表
     * @param page 分页对象
     * @param userId 用户ID
     * @return 收藏文章列表
     */
    Page<CollectionTargetVO> selectCollectionArticleList(Page<CollectionTargetVO> page, @Param("userId") Long userId);

    Page<CollectionTargetVO> selectCollectionMediaResourceList(Page<CollectionTargetVO> page,@Param("userId") Long userId);
}