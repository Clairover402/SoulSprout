package com.future.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentClassVO {
    private Long classID;
    private String grade;
    private String studentClass;
    private String teacherName;
    private String status;
}
