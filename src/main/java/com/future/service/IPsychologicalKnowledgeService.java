package com.future.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.future.domain.DTO.PsychologicalKnowledgeDTO;
import com.future.domain.PsychologicalKnowledge;
import com.future.domain.Result;

public interface IPsychologicalKnowledgeService extends IService<PsychologicalKnowledge> {
    Result saveKnowledge(PsychologicalKnowledgeDTO knowledge);

    Result getKnowledge(Long id);
}
