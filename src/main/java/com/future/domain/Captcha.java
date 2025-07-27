package com.future.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Captcha {
    private int id;
    private String email;
    private int captchaCode;
    private LocalDateTime createAt;


}
