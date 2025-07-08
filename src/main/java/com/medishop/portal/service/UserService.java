package com.medishop.portal.service;

import com.medishop.portal.dto.SignUpDTO;
import org.springframework.stereotype.Service;

@Service
public interface UserService {
    public Long signUp(SignUpDTO signUpDto) ;
}
