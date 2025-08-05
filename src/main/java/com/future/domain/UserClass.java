package com.future.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserClass {
    private Long id;
    private Long userId;
    private Long classId;
    private LocalDateTime joinedAt;
}
