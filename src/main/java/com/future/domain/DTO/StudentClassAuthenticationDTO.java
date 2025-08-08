package com.future.domain.DTO;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StudentClassAuthenticationDTO {
    private String className;
    private String applicationReason;    // 申请理由


}
