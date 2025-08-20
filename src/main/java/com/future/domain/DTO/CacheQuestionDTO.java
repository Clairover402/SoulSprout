package com.future.domain.DTO;


import com.future.allUtils.enums.QuestionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;



@Data
@AllArgsConstructor
@NoArgsConstructor
public class CacheQuestionDTO  {
    /**
     *  问题id
     */
    private Long id;
    /**
     *  问题排序
     */
    private Integer sortOrder;
    /**
     * 问题内容
     */
    private String content;

    /**
     *  类型
     */
    private QuestionType questionType;
    /**
     *  选项列表
     */
    private List<CacheOptionDTO> options;

    public String getId() {
        if (id == null) {
            return null;
        }
        return id.toString();
    }

}
