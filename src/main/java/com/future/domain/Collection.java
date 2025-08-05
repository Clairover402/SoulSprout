package com.future.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("collection")
public class Collection {
    private Long id;
    private String targetType;
    private Long targetId;
    private Long userId;
    private LocalDateTime createdAt;
    private Integer isDeleted;
}