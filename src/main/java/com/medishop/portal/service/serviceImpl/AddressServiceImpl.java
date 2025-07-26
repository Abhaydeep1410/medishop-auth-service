package com.medishop.portal.service.serviceImpl;

import com.medishop.portal.dto.AddressDTO;
import com.medishop.portal.entity.Address;
import com.medishop.portal.entity.User;
import com.medishop.portal.exceptions.ResourceNotFoundException;
import com.medishop.portal.repository.AddressRepository;
import com.medishop.portal.repository.UserRepository;
import com.medishop.portal.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final ModelMapper modelMapper;
    private final UserRepository userRepository;

    @Override
    public Long addAdress(Long id, AddressDTO addressDTO) {
        User user=userRepository.findById(id).orElseThrow(()->
                new ResourceNotFoundException("User with id "+id+" not found"));
        Address address=modelMapper.map(addressDTO, Address.class);
        address.setUser(user);
        Address save= addressRepository.save(address);
        return save.getId();
    }

    @Override
    public List<AddressDTO> getAllAddress(Long id) {
        User user=userRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("User with id "+id+" not found"));
        List<Address> address=addressRepository.findByUser(user);
        return address.stream().
                map(add-> modelMapper.map(add,AddressDTO.class)).toList();
    }

    @Override
    public AddressDTO updateAddress(Long id, AddressDTO addressDTO, User userPrincipal) {
        Address address=addressRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Address with id "+id+" not found"));
        if(!address.getUser().getId().equals(userPrincipal.getId())){
            throw new AccessDeniedException("You are not allowed to update this address");
        }
        modelMapper.map(addressDTO, address);
        Address saved=addressRepository.save(address);
        return modelMapper.map(saved,AddressDTO.class);
    }

    @Override
    public void deleteAddress(Long id, User userPrincipal) {
        Address address=addressRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Address with id "+id+" not found"));
        if(!address.getUser().getId().equals(userPrincipal.getId())){
            throw new AccessDeniedException("You are not allowed to delete this address");
        }
        addressRepository.delete(address);
    }
}
