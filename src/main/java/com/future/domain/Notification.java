package com.future.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Notification {
    private Long Id;
    private Long userId;
    private String content;
    private String notificationType;
    private Long relatedId;
    private int isRead;
    private Date createdAt;
    private Long operator;
}
