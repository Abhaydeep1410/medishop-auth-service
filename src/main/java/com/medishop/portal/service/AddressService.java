package com.medishop.portal.service;

import com.medishop.portal.dto.AddressDTO;
import com.medishop.portal.entity.User;

import java.util.List;

public interface AddressService {
    Long addAdress(Long id, AddressDTO addressDTO);

    List<AddressDTO> getAllAddress(Long id);

    AddressDTO updateAddress(Long id, AddressDTO addressDTO, User userPrincipal);

    void deleteAddress(Long id, User userPrincipal);
}
