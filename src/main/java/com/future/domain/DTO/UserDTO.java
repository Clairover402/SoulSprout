package com.future.domain.DTO;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    private String account;
    private String email;
    private String role;
    private String avatar;
    private String username;
    private String gender;
    private String bio;
    private Integer status;
    private Integer isCertified;
    private String address;
    private String lastLoginAt;
    private String createdAt;
    private String updatedAt;
    private String studentClass;
    private Long studentClassId;
}
