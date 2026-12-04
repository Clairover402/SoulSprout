package com.future.domain;

import lombok.Data;

import java.util.Date;
@Data
public class Class {
    private Long Id;
    private String className;
    private String grade;
    private Long teacherId;
    private Date createdAt;
    private Date updatedAt;
}
