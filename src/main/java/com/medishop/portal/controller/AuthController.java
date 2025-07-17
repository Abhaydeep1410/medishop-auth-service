package com.medishop.portal.controller;

import com.medishop.portal.advice.ApiResponse;
import com.medishop.portal.dto.LoginDTO;
import com.medishop.portal.dto.LoginResponseDto;
import com.medishop.portal.dto.SignUpDTO;
import com.medishop.portal.service.AuthService;
import com.medishop.portal.service.SessionService;
import com.medishop.portal.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final UserService userService;


    @Value("${deploy.env}")
    private String deployEnv;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@RequestBody LoginDTO loginDto, HttpServletResponse response, HttpServletRequest request) {
        log.info("API Request: login request ");
        LoginResponseDto loginResponseDto=authService.login(loginDto);

        log.debug("API Response: generated jwt token: {} ", loginResponseDto.getJwtToken());

        Cookie cookie=new Cookie("refreshToken",loginResponseDto.getRefreshToken());
        cookie.setHttpOnly(true);
        cookie.setSecure("production".equals(deployEnv));
        response.addCookie(cookie);

        return ResponseEntity.ok(new ApiResponse<>(loginResponseDto));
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
        String refreshToken=Arrays.stream(request.getCookies())
                .filter(cookie -> cookie.getName().equals("refreshToken"))
                .findFirst()
                .map(Cookie::getValue)
                .orElseThrow(()->new AuthenticationServiceException("Missing token cookie"));

        LoginResponseDto loginResponseDto= authService.refreshToken(refreshToken);
        return ResponseEntity.ok(new ApiResponse<>(loginResponseDto));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<?>> logout(HttpServletRequest request,HttpServletResponse response){
        Cookie cookie=new Cookie("refreshToken",null);
        cookie.setHttpOnly(true);
        cookie.setSecure("production".equals(deployEnv));
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        return ResponseEntity.ok(new ApiResponse<>("Logout successful"));
    }
}
