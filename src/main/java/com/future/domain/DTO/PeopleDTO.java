package com.future.domain.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PeopleDTO {
    private String avatar;
    private String userId;
    private String username;
    private String bio;
    private LocalDateTime createdTime;
}
