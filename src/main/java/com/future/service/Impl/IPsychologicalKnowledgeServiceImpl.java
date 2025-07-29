package com.future.service.Impl;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.future.allUtils.utils.CacheClient;
import com.future.allUtils.utils.SecurityUtils;
import com.future.domain.DTO.PsychologicalKnowledgeDTO;
import com.future.domain.PsychologicalKnowledge;
import com.future.domain.Result;
import com.future.mapper.PsychologicalKnowledgeMapper;
import com.future.service.IPsychologicalKnowledgeService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import java.util.concurrent.TimeUnit;

import static com.future.allUtils.constants.RedisConstants.PSYCHOLOGICAL_KNOWLEDGE_KEY;

@Service
public class IPsychologicalKnowledgeServiceImpl extends ServiceImpl<PsychologicalKnowledgeMapper, PsychologicalKnowledge> implements IPsychologicalKnowledgeService {
     @Resource
     private CacheClient cacheClient;
    @Override
    public Result saveKnowledge(PsychologicalKnowledgeDTO knowledgeDTO) {
        //1.获取当前用户id
      //  Long currentUserId = SecurityUtils.getCurrentUserId();
        Long currentUserId = 1L;

        //1.对文章内容进行base64编码
        String encodeUrlSafe = Base64.encodeUrlSafe(knowledgeDTO.getContent());

        PsychologicalKnowledge knowledge = new PsychologicalKnowledge();
        //3.文章入数据库
        boolean save = save(knowledge
                .setAuthorId(currentUserId)
                .setTitle(knowledgeDTO.getTitle())
                .setKnowledgeType(knowledgeDTO.getKnowledgeType())
                .setContent(encodeUrlSafe)
        );
        //4.缓存入数据库
        if(save){
            cacheClient.setWithLogicalExpire(PSYCHOLOGICAL_KNOWLEDGE_KEY+knowledge.getId(),knowledge,30L, TimeUnit.DAYS);
        }else {
            return Result.fail("发布失败");
        }
        return Result.ok("发布成功");
    }

    @Override
    public Result getKnowledge(Long id) {
        PsychologicalKnowledge knowledge = cacheClient.queryWithLogicalExpire(PSYCHOLOGICAL_KNOWLEDGE_KEY , id, PsychologicalKnowledge.class, this::getById, 30L, TimeUnit.DAYS);
        if(ObjectUtil.isNull(knowledge)){
            return Result.fail("获取失败");
        }
        return Result.ok( knowledge.setContent(Base64.decodeStr(knowledge.getContent())));
    }

    //TODO : 常驻心里知识
}
