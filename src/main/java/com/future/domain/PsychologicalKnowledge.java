package com.future.domain;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class PsychologicalKnowledge {
    @TableId(type = IdType.AUTO)
    private Long id;
    /**title
     * 标题
     */
    private String title;
    /**
     * 内容
     */
    private String content;
    /**
     *  作者的id
     */
    private Long authorId;
    /**
     * 知识类型  ：心理健康、人际关系、情感、学习心理学
     */
    private String knowledgeType;
    /**
     *  标签 ： 抑郁症  、 压力 、 行为主义、审讯
     */
    private String tag;
    /**
     * 浏览量
     */
    private Integer views;
    /**
     * 来源
     */
    private String source;
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    private Long LikeCount;
    private Long CollectionCount;
    private Long CommentCount;
}