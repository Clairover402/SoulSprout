package com.future.domain.vo;

import com.future.allUtils.utils.DateUtil;
import com.future.domain.DTO.QuestionDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuestionnaireVO {
    /**
     *  问卷标题
     */
    private String title;
    /**
     *  问卷描述
     */
    private String description;
    /**
     * 问卷发布状态·0：未发布，1：已发布
     */
    private Integer publishStatus;
    /**
     *  问题列表
     */
    private List<QuestionDTO> questions;
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    /**
     * 问卷截止日期
     */
    private LocalDateTime expiredTime;

    public String getCreatedAt() {
        return DateUtil.dateFormat(createdAt);
    }
    public String getUpdatedAt() {
        return DateUtil.dateFormat(updatedAt);
    }
    public String getExpiredTime() {
        return DateUtil.dateFormat(expiredTime);
    }
}
