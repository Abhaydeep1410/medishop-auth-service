package com.medishop.portal.service.serviceImpl;

import com.medishop.portal.dto.SignUpDTO;
import com.medishop.portal.dto.UserDto;
import com.medishop.portal.entity.User;
import com.medishop.portal.exceptions.ResourceNotFoundException;
import com.medishop.portal.service.UserService;
import com.medishop.portal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Long signUp(SignUpDTO signUpDto) {
        Optional<User> user = userRepository.findByEmail(signUpDto.getEmail());
        if (user.isPresent()) {
            throw new BadCredentialsException("Email already in use");
        }
        User userEntity= modelMapper.map(signUpDto,User.class);
        userEntity.setPasswordHash(passwordEncoder.encode(signUpDto.getPassword()));
        User savedUser = userRepository.save(userEntity);
        return savedUser.getId();
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
         return userRepository.findByEmail(username)
                 .orElseThrow(()->new BadCredentialsException("User with email "+username+" not found"));
    }

    @Override
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(()->new BadCredentialsException("User with id "+userId+" not found"));
    }

    @Override
    public UserDto getCurrentUserProfile(User user) {
        return modelMapper.map(user,UserDto.class);
    }

    @Override
    public void updateCurrentUserProfile(UserDto userDto, User user) {
        user.setName(userDto.getName());
        user.setEmail(userDto.getEmail());
        user.setPhone(userDto.getPhone());
        userRepository.save(user);
    }
}
