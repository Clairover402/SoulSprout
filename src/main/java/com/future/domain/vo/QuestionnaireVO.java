package com.future.domain.vo;

import com.future.allUtils.utils.DateUtil;
import com.future.domain.DTO.CacheQuestionDTO;
import com.future.domain.DTO.QuestionDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class QuestionnaireVO {
    /**
     *  创建者姓名
     */
    private String creatorName;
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
    private List<CacheQuestionDTO> questions;
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    /**
     * 问卷开始日期
     */
    private LocalDateTime startAt;
    /**
     * 问卷截止日期
     */
    private LocalDateTime expiredAt;
    /**
     * 下发班级
     */
    private String className;

    /**
     *  总分
     */
   private Integer totalScore;

}
