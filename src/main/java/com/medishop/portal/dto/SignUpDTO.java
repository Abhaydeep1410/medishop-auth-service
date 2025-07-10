package com.medishop.portal.dto;

import lombok.Data;

@Data
public class SignUpDTO {
    private String email;
    private String password;
    private Long phoneNumber;
    private String firstName;
    private String lastName;

}
