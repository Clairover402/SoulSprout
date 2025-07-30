package com.future.domain.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class PermissionDTO {
    private Long id;
    private String permissionName;
    private String permissionCode;
    private String description;

}
