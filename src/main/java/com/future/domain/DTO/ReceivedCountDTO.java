package com.future.domain.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReceivedCountDTO {
    private Long likeCount;
    private Long collectionCount;
    private Long commentCount;
    private Long followingCount;
    private Long fansCount;

    public ReceivedCountDTO(Long likeCount, Long collectionCount, Long commentCount) {
        this.likeCount = likeCount;
        this.collectionCount = collectionCount;
        this.commentCount = commentCount;
    }
}
