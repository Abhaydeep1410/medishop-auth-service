package com.medishop.portal.controller;

import com.medishop.portal.advice.ApiResponse;
import com.medishop.portal.dto.LoginDTO;
import com.medishop.portal.dto.SignUpDTO;
import com.medishop.portal.service.AuthService;
import com.medishop.portal.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth/api")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public ResponseEntity<ApiResponse<?>> login(@RequestBody LoginDTO loginDto){
        log.info("API Request: login request ");
        String token=authService.login(loginDto);
        log.debug("API Response: generated jwt token: {} ", token);
        return ResponseEntity.ok(new ApiResponse<>(token));
    }

    public ResponseEntity<ApiResponse<?>> signUp(@RequestBody SignUpDTO signUpDto){
        log.info("API Request: signUp request ");
        Long userId=userService.signUp(signUpDto);
        log.debug("API Response: generated jwt userId: {} ", userId);
        return ResponseEntity.ok(new ApiResponse<>("SignUp successful with id "+userId));

    }
}
