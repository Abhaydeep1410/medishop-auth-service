package com.medishop.auth.service;

import com.medishop.auth.dto.LoginDTO;
import com.medishop.auth.dto.LoginResponseDto;
import org.springframework.stereotype.Service;

@Service
public interface AuthService {
    LoginResponseDto login(LoginDTO loginDto);

    LoginResponseDto refreshToken(String refreshToken);
}
