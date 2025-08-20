package com.future.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckIsLikeVO {
    private boolean isLiked;
    private Long likeCount;
    private boolean isCollected;
    private Long collectionCount;
}
