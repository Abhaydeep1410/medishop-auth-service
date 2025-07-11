package com.medishop.portal.controller;

import com.medishop.portal.advice.ApiResponse;
import com.medishop.portal.dto.LoginDTO;
import com.medishop.portal.dto.SignUpDTO;
import com.medishop.portal.service.AuthService;
import com.medishop.portal.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@RequestBody LoginDTO loginDto, HttpServletResponse response, HttpServletRequest request) {
        log.info("API Request: login request ");
        String token=authService.login(loginDto);
        log.debug("API Response: generated jwt token: {} ", token);

        Cookie cookie=new Cookie("token",token);
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
        return ResponseEntity.ok(new ApiResponse<>(token));
    }


    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<?>> signUp(@RequestBody SignUpDTO signUpDto){
        log.info("API Request: signUp request ");
        Long userId=userService.signUp(signUpDto);
        log.debug("API Response: generated jwt userId: {} ", userId);
        return ResponseEntity.ok(new ApiResponse<>("SignUp successful with id "+userId));

    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<?>> refresh(HttpServletRequest request){
        log.info("API Request: refresh request ");
        return null;

    }
}
