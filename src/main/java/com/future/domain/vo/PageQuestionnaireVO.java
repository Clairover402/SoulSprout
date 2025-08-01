package com.future.domain.vo;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class PageQuestionnaireVO {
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
}
