package com.medishop.portal.service;

import com.medishop.portal.dto.LoginDTO;
import com.medishop.portal.dto.LoginResponseDto;
import org.springframework.stereotype.Service;

@Service
public interface AuthService {
    LoginResponseDto login(LoginDTO loginDto);

    LoginResponseDto refreshToken(String refreshToken);
}
