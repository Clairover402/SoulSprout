package com.future.domain.vo;



import com.future.allUtils.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 *  管理端·问卷列表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageQuestionnaireVoForT {
    /**
     * 问卷ID
     */
    private Long id;
    /**
     * 问卷标题
     */
    private String title;
    /**
     * 问卷描述
     */
    private String description;
    /**
     * 问卷发布状态·0：未发布，1：已发布
     */
    private Integer publishStatus;
    /**
     * 问卷创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 问卷更新时间
     */
    private LocalDateTime updatedAt;
    /**
     * 问卷开始时间
     */
    private LocalDateTime startAt;
    /**
     * 问卷截止时间
     */
    private LocalDateTime expiredAt;
    /**
     * 问卷下发班级
     */
    private String className;


    public String getStartAt(){
        return DateUtil.dateFormat(startAt);
    }
    public String getExpiredAt(){
        return DateUtil.dateFormat(expiredAt);
    }
    public String getCreatedAt(){
        return DateUtil.dateFormat(createdAt);
    }
    public String getUpdatedAt(){
        return DateUtil.dateFormat(updatedAt);
    }
}
