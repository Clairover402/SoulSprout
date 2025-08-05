package com.future.domain.DTO;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CacheOptionDTO extends OptionDTO {
    /**
     *  选项id
     */
    private Long id;
}
