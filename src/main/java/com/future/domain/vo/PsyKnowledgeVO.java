package com.future.domain.vo;



import com.future.allUtils.utils.DateUtil;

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
public class PsyKnowledgeVO {
    private Long id ;
    private String title;
    private Integer views;
    private List<String> tags;
    private String knowledgeType;
    private LocalDateTime createAt;
    private LocalDateTime updateAt;

    public String getCreateAt() {
        return DateUtil.dateFormat(createAt);
    }
    public String getUpdateAt() {
        return DateUtil.dateFormat(updateAt);
    }
}
