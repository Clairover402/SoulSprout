package com.future.domain.vo;


import io.swagger.models.auth.In;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PsyKnowledgeVO {
    private Long id ;
    private String title;
    private Integer views;
    private String knowledgeType;
    private LocalDateTime createAt;
    private LocalDateTime updateAt;
}
