package com.medishop.portal.dto;

import com.medishop.portal.enums.Role;
import lombok.Data;

import java.util.Set;

@Data
public class SignUpDTO {
    private String email;
    private String password;
    private Long phoneNumber;
    private String name;
    private Set<Role> roles;

}
