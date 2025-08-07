package com.future.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.domain.DTO.PermissionDTO;
import com.future.domain.Permission;
import com.future.domain.Result;
import com.future.domain.Tag;
import com.future.mapper.TagMapper;
import com.future.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TagServiceImpl extends ServiceImpl<TagMapper, Tag> implements TagService {
    @Autowired
    private TagMapper tagMapper;
    @Override
    public Result saveTag(String name) {
        // 1. 校验：名称非空
        if (name == null || name.trim().isEmpty()) {
            return Result.fail("标签名称不能为空");
        }

        // 2. 查重：避免重复标签
        QueryWrapper<Tag> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("name", name.trim()); // trim 处理空格
        Tag existTag = tagMapper.selectOne(queryWrapper);
        if (existTag != null) {
            return Result.fail("标签已存在");
        }

        // 3. 构建实体类，设置默认值
        Tag tag = new Tag();

        tag.setName(name.trim());
        tag.setCreatedAt(LocalDateTime.now()); // 后端生成时间

        // 4. 保存到数据库
        try {
            int rows = tagMapper.insert(tag);
            if (rows > 0) {
                // 插入成功后，id已被数据库自动生成并回填
                Long generatedId = tag.getId();
                return Result.ok("标签保存成功，id为：" + generatedId);
            }
            return Result.fail("标签保存失败，原因：数据库插入失败");
        } catch (Exception e) {
            return Result.fail("标签保存失败，原因：" + e.getMessage());
        }


    }

    @Override
    public Long selectTagIdByName(String name) {
        QueryWrapper<Tag> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("name", name);
        Tag tag = tagMapper.selectOne(queryWrapper);
        if (tag != null) {
            return tag.getId();
        }
        return null;
    }
    @Override
    public List<Long> selectTagIdsByNames(List<String> tagNames) {
        // 1. 构建查询条件：精确匹配标签名称
        QueryWrapper<Tag> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("name", tagNames);  // 按名称精确查询

        // 2. 执行查询，获取标签列表
        List<Tag> tags = tagMapper.selectList(queryWrapper);

        // 3. 转换为ID列表（避免返回null，若无结果返回空列表）
        if (tags == null || tags.isEmpty()) {
            return new ArrayList<>();  // 返回空列表而非null，便于前端处理
        }

        // 4. 提取每个标签的ID并返回
        return tags.stream()
                .map(Tag::getId)    // 提取id字段
                .collect(Collectors.toList());
    }

    @Override
    public Result selectByPage(Integer pageNum, Integer pageSize) {
        IPage<Tag> page = new Page<>(pageNum, pageSize);
        IPage<Tag> tagPage = this.page(page);
        return Result.ok(tagPage);
    }

}
