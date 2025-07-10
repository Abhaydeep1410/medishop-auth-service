package com.medishop.portal.service.serviceImpl;

import com.medishop.portal.dto.SignUpDTO;
import com.medishop.portal.entity.User;
import com.medishop.portal.exceptions.ResourceNotFoundException;
import com.medishop.portal.service.UserService;
import com.medishop.portal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Override
    public Long signUp(SignUpDTO signUpDto) {
        Optional<User> user = userRepository.findByEmail(signUpDto.getEmail());
        if (user.isPresent()) {
            throw new BadCredentialsException("Email already in use");
        }
        User userEntity= modelMapper.map(signUpDto,User.class);
        User savedUser = userRepository.save(userEntity);
        return savedUser.getId();
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
         return userRepository.findByEmail(username)
                 .orElseThrow(()->new ResourceNotFoundException("User with email "+username+" not found"));
    }
}
