package com.medishop.auth.dto;

import com.medishop.auth.enums.Role;
import lombok.Data;

@Data
public class UserDto {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private Role role;
}
