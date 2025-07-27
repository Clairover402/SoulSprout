package com.future.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor

@TableName("role")
public class Role {

    private Long id;
    private String role_name;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
