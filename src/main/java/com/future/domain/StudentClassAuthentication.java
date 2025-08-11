package com.future.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StudentClassAuthentication {
    @TableId(type= IdType.AUTO)
    private Long id;                     // 申请记录ID
    private Long studentId;              // 学生ID（关联user表，需为学生角色）
    private Long classId;                // 申请加入的班级ID（关联class表）
    private String applicationReason;    // 申请理由（学生填写）
    private String applyType;           // 申请类型（加入班级/退出班级）
    private String status;               // 申请状态（待审核/已通过/已拒绝）
    private String rejectReason;         // 拒绝原因（班主任填写）
    private Long reviewerId;             // 审核人ID（关联user表，通常为班主任）
    private LocalDateTime appliedAt;     // 申请时间
    private LocalDateTime reviewedAt;    // 审核时间



}
