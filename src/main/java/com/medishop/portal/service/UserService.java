package com.medishop.portal.service;

import com.medishop.portal.dto.SignUpDTO;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public interface UserService extends UserDetailsService {
    public Long signUp(SignUpDTO signUpDto) ;
}
