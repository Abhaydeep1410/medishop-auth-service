package com.medishop.auth.controller;

import com.medishop.auth.advice.ApiResponse;
import com.medishop.auth.dto.LoginDTO;
import com.medishop.auth.dto.LoginResponseDto;
import com.medishop.auth.dto.SignUpDTO;
import com.medishop.auth.service.AuthService;
import com.medishop.auth.service.RateLimitingService;
import com.medishop.auth.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Authentication and authorization endpoints")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final RateLimitingService rateLimitingService;

    @Value("${deploy.env}")
    private String deployEnv;

    @Operation(
        summary = "User Login",
        description = "Authenticate user with email and password. Returns JWT access token and sets HTTP-only refresh token cookie."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Login successful"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Invalid credentials"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "429", description = "Too many requests - rate limit exceeded")
    })
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(
            @Valid @RequestBody LoginDTO loginDto, 
            HttpServletResponse response, 
            HttpServletRequest request) {
        
        String ipAddress = getClientIpAddress(request);
        log.info("Login attempt from IP: {} for email: {}", ipAddress, loginDto.getEmail());
        
        // Rate limiting check
        if (!rateLimitingService.isAllowedForLogin(ipAddress)) {
            log.warn("Rate limit exceeded for login from IP: {}", ipAddress);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(new ApiResponse<>("Too many login attempts. Please try again later."));
        }
        
        LoginResponseDto loginResponseDto = authService.login(loginDto);
        log.info("Login successful for user ID: {}", loginResponseDto.getUserId());

        // Set refresh token in HTTP-only cookie
        Cookie cookie = new Cookie("refreshToken", loginResponseDto.getRefreshToken());
        cookie.setHttpOnly(true);
        cookie.setSecure("production".equals(deployEnv));
        cookie.setPath("/");
        cookie.setMaxAge(30 * 24 * 60 * 60); // 30 days
        response.addCookie(cookie);

        return ResponseEntity.ok(new ApiResponse<>(loginResponseDto));
    }

    @Operation(
        summary = "User Registration",
        description = "Register a new user account with email, password, name, and phone number."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Registration successful"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input or validation error"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Email already exists"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "429", description = "Too many requests - rate limit exceeded")
    })
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<?>> signUp(
            @Valid @RequestBody SignUpDTO signUpDto,
            HttpServletRequest request) {
        
        String ipAddress = getClientIpAddress(request);
        log.info("Signup attempt from IP: {} for email: {}", ipAddress, signUpDto.getEmail());
        
        // Rate limiting check
        if (!rateLimitingService.isAllowedForSignup(ipAddress)) {
            log.warn("Rate limit exceeded for signup from IP: {}", ipAddress);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(new ApiResponse<>("Too many signup attempts. Please try again later."));
        }
        
        Long userId = userService.signUp(signUpDto);
        log.info("Signup successful for user ID: {}", userId);
        
        return ResponseEntity.ok(new ApiResponse<>("Signup successful with ID: " + userId));
    }

    @Operation(
        summary = "Refresh Access Token",
        description = "Generate a new access token using the refresh token from HTTP-only cookie."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Token refreshed successfully"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Invalid or expired refresh token"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Missing refresh token cookie")
    })
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<?>> refresh(HttpServletRequest request) {
        log.info("Token refresh request");
        
        String refreshToken = Arrays.stream(request.getCookies())
                .filter(cookie -> cookie.getName().equals("refreshToken"))
                .findFirst()
                .map(Cookie::getValue)
                .orElseThrow(() -> new AuthenticationServiceException("Missing refresh token cookie"));

        LoginResponseDto loginResponseDto = authService.refreshToken(refreshToken);
        log.info("Token refreshed successfully for user ID: {}", loginResponseDto.getUserId());
        
        return ResponseEntity.ok(new ApiResponse<>(loginResponseDto));
    }

    @Operation(
        summary = "User Logout",
        description = "Logout user by clearing the refresh token cookie."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Logout successful")
    })
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<?>> logout(HttpServletRequest request, HttpServletResponse response) {
        log.info("Logout request");
        
        Cookie cookie = new Cookie("refreshToken", null);
        cookie.setHttpOnly(true);
        cookie.setSecure("production".equals(deployEnv));
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        
        log.info("Logout successful");
        return ResponseEntity.ok(new ApiResponse<>("Logout successful"));
    }

    /**
     * Extract client IP address from request
     * Handles proxy headers (X-Forwarded-For, X-Real-IP)
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}
