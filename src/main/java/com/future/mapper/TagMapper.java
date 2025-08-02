package com.future.mapper;

import com.future.domain.Tag;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TagMapper extends BaseMapper<Tag> {
    /**
     * 根据标签名称查询标签ID
     * @param name 标签名称
     * @return 标签ID
     */
    Long selectTagIdByName(String name);

    /**
     * 根据标签ID查询标签名称
     * @param tagId 标签ID
     * @return 标签名称
     */
    String selectTagNameById(Long tagId);
}
