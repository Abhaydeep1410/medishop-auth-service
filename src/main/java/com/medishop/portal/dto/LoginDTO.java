package com.medishop.portal.dto;

import lombok.Data;

@Data
public class LoginDTO {
    private String email;
    private String password;
    private Long phoneNumber;
}
