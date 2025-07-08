package com.medishop.portal.service.serviceImpl;

import com.medishop.portal.dto.LoginDTO;
import com.medishop.portal.service.AuthService;
import com.medishop.portal.service.JwtService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final JwtService jwtService;


    @Override
    public String login(LoginDTO loginDto) {
        return "";
    }
}
