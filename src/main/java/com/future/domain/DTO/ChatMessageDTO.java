package com.future.domain.DTO;

import lombok.Data;

@Data
public class ChatMessageDTO {
    private String chatRoomId;
    private String content;
    private Integer MessageType;
}
