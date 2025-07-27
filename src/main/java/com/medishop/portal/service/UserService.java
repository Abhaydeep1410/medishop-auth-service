package com.medishop.portal.service;

import com.medishop.portal.dto.SignUpDTO;
import com.medishop.portal.dto.UserDto;
import com.medishop.portal.entity.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public interface UserService extends UserDetailsService {
    public Long signUp(SignUpDTO signUpDto) ;
    public User getUserById(Long userId);

    UserDto getCurrentUserProfile(User user);
    void updateCurrentUserProfile(UserDto userDto,User user);
}
