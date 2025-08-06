package com.future.domain.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class CollectionDTO {
    private Long targetId;
    private String targetType;
    private Integer targetTypeId;
    private Long userId;
    private Long articleId;
}