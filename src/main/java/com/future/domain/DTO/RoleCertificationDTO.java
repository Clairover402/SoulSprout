package com.future.domain.DTO;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class RoleCertificationDTO {
    private Long id;
    private String realName;
    private String idCard;//身份证
    private String phone;
    private String address;

    private String role;
}
