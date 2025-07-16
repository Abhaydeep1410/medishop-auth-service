package com.medishop.portal.service.serviceImpl;

import com.medishop.portal.dto.LoginDTO;
import com.medishop.portal.dto.LoginResponseDto;
import com.medishop.portal.entity.User;
import com.medishop.portal.service.AuthService;
import com.medishop.portal.service.JwtService;
import com.medishop.portal.service.SessionService;
import com.medishop.portal.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final SessionService sessionService;

    @Override
    public LoginResponseDto login(LoginDTO loginDto) {
        Authentication authenticate = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.getEmail(), loginDto.getPassword())
        );
        User user = (User) authenticate.getPrincipal();
        String jwtToken=jwtService.generateToken(user);
        String refreshToken=jwtService.generateRefreshToken(user);
        sessionService.generateNewSession(user,refreshToken);
        return new LoginResponseDto(user.getId(),jwtToken,refreshToken);
    }

    @Override
    public LoginResponseDto refreshToken(String refreshToken) {
        Long userId=jwtService.getUserIdFromToken(refreshToken);
        sessionService.validateSession(refreshToken);
        User user=userService.getUserById(userId);

        String jwtToken=jwtService.generateToken(user);
        return new LoginResponseDto(user.getId(),jwtToken,refreshToken);
    }
}
