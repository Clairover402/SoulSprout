package com.future.domain.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class PsychologicalKnowledgeDTO {
    /**
     *  标题
     */
    private String title;
    /**
     * 知识类型 ； 心理健康、人际关系、情感、学习心理学
     */
    private String knowledgeType;
    /*
    * 标签  ： 抑郁症  、 压力 、 行为主义、审讯
    * */
    private List<String> tag;
    /**
     *  内容
     */
    private String content;
    /**
     *  来源
     */
    private String source;
}
