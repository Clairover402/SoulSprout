package com.future.domain.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class PermissionDTO {
    private Long id;
    private String permission_name;
    private String permission_code;
    private String description;

}
