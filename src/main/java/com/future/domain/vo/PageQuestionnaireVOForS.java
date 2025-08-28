package com.future.domain.vo;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class PageQuestionnaireVOForS {
    /**
     *  问卷的id
     */
     private Long id;
    /**
     *  问卷标题
     */
    private String title;
    /**
     *  问卷描述
     */
    private String description;
    /**
     *  创建者id
     */
    private Long creatorId;
    /**
     *  创建者姓名
     */
    private String creatorName;
    /**
     *  创建者头像
     */
    private String creatorAvatar;
    /**
     *  问卷开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startAt;
    /**
     *  问卷结束时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expiredAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    /**
     * 问卷是否作答 1: 已做答 0：未作答
     */
    private  int status;
}
