package com.future.domain.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MembersDTO {
    private String avatar;
    private Long chatRoomId;
    private Long userId;
    private int isOnline;
    private Date joinedAt;
    private String username;
}

