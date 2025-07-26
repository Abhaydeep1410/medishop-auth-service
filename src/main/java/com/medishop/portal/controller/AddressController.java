package com.medishop.portal.controller;

import com.medishop.portal.advice.ApiResponse;
import com.medishop.portal.dto.AddressDTO;
import com.medishop.portal.entity.User;
import com.medishop.portal.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/address")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @PostMapping
    public ResponseEntity<ApiResponse<?>> addAddress(
            @RequestBody AddressDTO addressDTO,
            @AuthenticationPrincipal User userPrincipal
    ) {
        Long id=addressService.addAdress(userPrincipal.getId(),addressDTO);
        return ResponseEntity.ok(new ApiResponse<>("Address successfully saved with id: "+id));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllAddress(@AuthenticationPrincipal User userPrincipal) {
        List<AddressDTO> allAddress=addressService.getAllAddress(userPrincipal.getId());
        return ResponseEntity.ok(new ApiResponse<>(allAddress));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateAddress(@PathVariable Long id,@RequestBody AddressDTO addressDTO, @AuthenticationPrincipal User userPrincipal) {
        AddressDTO address=addressService.updateAddress(id,addressDTO, userPrincipal);
        return ResponseEntity.ok(new ApiResponse<>(address));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteAddress(@PathVariable Long id, @AuthenticationPrincipal User userPrincipal) {
        addressService.deleteAddress(id, userPrincipal);
        return ResponseEntity.ok(new ApiResponse<>("Successfully deleted address with id: "+id));
    }
}
