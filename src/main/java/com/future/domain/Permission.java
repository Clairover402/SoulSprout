package com.future.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@AllArgsConstructor
@NoArgsConstructor

@TableName("permission")
public class Permission {
    private Long id;
    private String permissionName;
    private String permissionCode;//普通学生为1，教师为2，心理医生为3，超级管理员为4
    private String description;
    private LocalDateTime createdAt;
}
