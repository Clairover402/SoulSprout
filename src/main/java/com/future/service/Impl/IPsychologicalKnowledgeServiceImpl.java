package com.future.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.ObjectUtil;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.future.allUtils.utils.CacheClient;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.DTO.PageDTO;
import com.future.domain.DTO.PsychologicalKnowledgeDTO;
import com.future.domain.PsychologicalKnowledge;
import com.future.domain.Result;
import com.future.domain.query.PsyKnowledgeQuery;
import com.future.domain.vo.PsyKnowledgeVO;
import com.future.mapper.PsychologicalKnowledgeMapper;
import com.future.service.IPsychologicalKnowledgeService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;


import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


import static com.future.allUtils.constants.RedisCacheConstants.PSYCHOLOGICAL_KNOWLEDGE_PREFIX;
import static com.future.allUtils.constants.RedisCacheConstants.PSYCHOLOGICAL_KNOWLEDGE_VIEWS_PREFIX;


@Service
@Slf4j
public class IPsychologicalKnowledgeServiceImpl extends ServiceImpl<PsychologicalKnowledgeMapper, PsychologicalKnowledge> implements IPsychologicalKnowledgeService {

     @Resource
     private StringRedisTemplate stringRedisTemplate;
     @Resource
     private CacheClient cacheClient;

    @Override
    public Result saveKnowledge(PsychologicalKnowledgeDTO knowledgeDTO) {
        //1.获取当前用户id
        Long currentUserId = SecurityUtils.getCurrentUserId();

        //2.对文章内容进行base64编码
        String encodeUrlSafe = Base64.encodeUrlSafe(knowledgeDTO.getContent());

        PsychologicalKnowledge knowledge = new PsychologicalKnowledge();
        List<String> tag = knowledgeDTO.getTag();
         StringBuffer sb = new StringBuffer();
         for(int i=0;i<tag.size();i++){
             sb.append(tag.get(i));
             if(i != tag.size()-1){
                 sb.append(",");
             }
         }
         log.info(sb.toString());

        //3.文章入数据库
        boolean save = save(knowledge
                .setAuthorId(currentUserId)
                .setTitle(knowledgeDTO.getTitle())
                .setKnowledgeType(knowledgeDTO.getKnowledgeType())
                .setContent(encodeUrlSafe)
                .setTag(sb.toString())
                .setViews(0)
        );
        //4.redis缓存浏览量
        if(save){
            stringRedisTemplate.opsForZSet().add(PSYCHOLOGICAL_KNOWLEDGE_VIEWS_PREFIX, String.valueOf(knowledge.getId()),0);
            return Result.ok("发布成功");
        }else {
            return Result.fail("发布失败");
        }
    }

    @Override
    public Result getKnowledge(Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        PsychologicalKnowledge knowledge = cacheClient.queryWithLogicalExpire(PSYCHOLOGICAL_KNOWLEDGE_PREFIX , id, PsychologicalKnowledge.class, this::getById, 7L, TimeUnit.DAYS);
        if(ObjectUtil.isNull(knowledge)) {
            knowledge = baseMapper.selectById(id);
            if (ObjectUtil.isNotNull(knowledge)) {
                //缓存入数据库
                cacheClient.setWithLogicalExpire(PSYCHOLOGICAL_KNOWLEDGE_PREFIX + knowledge.getId(), knowledge, 7L, TimeUnit.DAYS);
            }
            if(ObjectUtil.isNull(knowledge)){
                return Result.fail("心理知识不存在");
            }
        }
        //UV逻辑 : 统一用户一天内多次访问只算做一次
        //1.判断用户是否访问过
        String visit = stringRedisTemplate.opsForValue().get(PSYCHOLOGICAL_KNOWLEDGE_VIEWS_PREFIX + currentUserId);
        //访问过了，直接返回数据
        if(visit!=null){
            log.info("kowledge :{}", Base64.decodeStr(knowledge.getContent()));
            return Result.ok( knowledge.setContent(Base64.decodeStr(knowledge.getContent())));
        }
        //没有 ，更新数据库和缓存
        //记录一天
        stringRedisTemplate.opsForValue().setIfAbsent(PSYCHOLOGICAL_KNOWLEDGE_VIEWS_PREFIX+currentUserId,String.valueOf(true),1L, TimeUnit.DAYS);

        //更新数据库
        UpdateWrapper<PsychologicalKnowledge> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        updateWrapper.setSql("views= views+1");

        int update = baseMapper.update(knowledge, updateWrapper);
        if(update<0){
            return Result.fail("浏览量更新失败");
        }
        stringRedisTemplate.opsForZSet().incrementScore(PSYCHOLOGICAL_KNOWLEDGE_VIEWS_PREFIX, String.valueOf(knowledge.getId()),1);
        Double score = stringRedisTemplate.opsForZSet().score(PSYCHOLOGICAL_KNOWLEDGE_VIEWS_PREFIX, String.valueOf(knowledge.getId()));
        if (score != null) {
            knowledge.setViews(score.intValue());
        }
        log.info("kowledge :{}", Base64.decodeStr(knowledge.getContent()));
        return Result.ok( knowledge.setContent(Base64.decodeStr(knowledge.getContent())).setViews(knowledge.getViews()));
    }

    @Override
    public Result removeKnowledge(Long id) {
        boolean remove = removeById(id);
        if(remove){
            stringRedisTemplate.delete(PSYCHOLOGICAL_KNOWLEDGE_PREFIX+id);
            return Result.ok("删除成功");
        }
        return Result.fail("删除失败");
    }

    @Override
    public Result updateKnowledge(PsychologicalKnowledgeDTO knowledge, Long id) {
        PsychologicalKnowledge psychologicalKnowledge = BeanUtil.copyProperties(knowledge, PsychologicalKnowledge.class);
        psychologicalKnowledge.setId(id);
        boolean update = updateById(psychologicalKnowledge);
        if (update) {
            //删除缓存
            stringRedisTemplate.delete(PSYCHOLOGICAL_KNOWLEDGE_PREFIX + id);
            return Result.ok("更新成功");
        }
        return Result.fail("更新失败");
    }
    static final String[] KNOWLEDGE_COLUMN = {"created_at","updated_at","views"};

    @Override
    public Result listByPage(PsyKnowledgeQuery query) {
        String type  = query.getKnowledgeType();
        String title = query.getTitle();
        String content = query.getContent();
        Long authorId = query.getAuthorId();
        String sortBy = query.getSortBy();
        if (sortBy != null && !sortBy.isEmpty()) {
            if (Arrays.asList(KNOWLEDGE_COLUMN).contains(sortBy)) {
                query.setSortBy(sortBy);
            }else {
                return Result.fail("排序字段错误");
            }
        }


        Page<PsychologicalKnowledge> page = query.toMpPage();

        LambdaQueryWrapper<PsychologicalKnowledge> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(type!= null && !type.isEmpty(),PsychologicalKnowledge::getKnowledgeType,type)
                .like(title!= null && !title.isEmpty(),PsychologicalKnowledge::getTitle,title)
                .like(content!= null && !content.isEmpty(),PsychologicalKnowledge::getContent,content)
                .eq(authorId!= null  ,PsychologicalKnowledge::getAuthorId,authorId);


        // 2.查询
        page(page,wrapper);
        // 3.数据非空校验
        List<PsychologicalKnowledge> records = page.getRecords();
        if (records.size() <= 0) {
            // 无数据，返回空结果
            return  Result.ok("没有更多的数据");
        }
        List<PsychologicalKnowledge> collect = records.stream().map(knowledge -> {
            knowledge.setContent(Base64.decodeStr(knowledge.getContent()));
            return knowledge;
        }).collect(Collectors.toList());
        page.setRecords(collect);

        log.info("kowledge :{}", records);
        // 4.有数据，转换

        return Result.ok(PageDTO.pageConvert(page));

    }

    public Result PsyKnowledge(String type){
        LambdaQueryWrapper<PsychologicalKnowledge> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(PsychologicalKnowledge::getKnowledgeType,type);
        // 查询符合条件的所有心理知识
        List<PsychologicalKnowledge> knowledgeList = list(wrapper);
        log.info(knowledgeList.toString());


        // 检查列表是否为空
        if (knowledgeList.isEmpty()) {
            return Result.ok(null);
        }

        // 生成随机索引
        int randomIndex = new Random().nextInt(knowledgeList.size());
        log.info(randomIndex+"");
        PsychologicalKnowledge randomKnowledge = knowledgeList.get(randomIndex);

        return Result.ok(randomKnowledge);
    }
}
