package com.future.domain.DTO;

import lombok.Data;

@Data
public class SearchDTO {
    private String keyword;
    private Integer pageNum;
    private Integer pageSize;
    private Integer type;
}
