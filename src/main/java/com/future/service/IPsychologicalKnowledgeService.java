package com.future.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.future.domain.DTO.PsychologicalKnowledgeDTO;
import com.future.domain.PsychologicalKnowledge;
import com.future.domain.Result;
import com.future.domain.query.PsyKnowledgeQuery;

public interface IPsychologicalKnowledgeService extends IService<PsychologicalKnowledge> {
    Result saveKnowledge(PsychologicalKnowledgeDTO knowledge);

    Result getKnowledge(Long id);

    Result removeKnowledge(Long id);

    Result listByPage(PsyKnowledgeQuery query);

}
