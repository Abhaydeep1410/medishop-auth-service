package com.medishop.portal.service;

import com.medishop.portal.dto.LoginDTO;
import org.springframework.stereotype.Service;

@Service
public interface AuthService {
    String login(LoginDTO loginDto);
}
