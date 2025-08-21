package com.future.domain.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatRoomPrivateDTO {
    private String roomName;
    private String roomType;
    private String createdBy;
    private Date createdAt;
    private String RoomId;
    private String targetId;
    private String targetName;
    private String targetAvatar;
}
