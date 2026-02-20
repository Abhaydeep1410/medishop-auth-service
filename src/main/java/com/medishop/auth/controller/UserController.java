package com.medishop.auth.controller;

import com.medishop.auth.advice.ApiResponse;
import com.medishop.auth.dto.UserDto;
import com.medishop.auth.entity.User;
import com.medishop.auth.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/users")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<?>> getCurrentUserProfile(@AuthenticationPrincipal User user) {
        UserDto userDto = userService.getCurrentUserProfile(user);
        return ResponseEntity.ok(new ApiResponse<>(userDto));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<?>> updateCurrentUserProfile(@RequestBody UserDto userdto,
                                                                   @AuthenticationPrincipal User user) {
        userService.updateCurrentUserProfile(userdto, user);
        return ResponseEntity.ok(new ApiResponse<>("Updated successfully"));
    }
}
