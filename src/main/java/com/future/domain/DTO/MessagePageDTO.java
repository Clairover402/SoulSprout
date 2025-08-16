package com.future.domain.DTO;

import lombok.Data;

import java.util.List;

@Data
    public class MessagePageDTO {
        private List<MessageDTO> messages; // 当前页消息列表
        private String lastMessageId; // 游标（当前页最后一条消息ID）
        private Boolean hasMore; // 是否还有更多数据
    }

