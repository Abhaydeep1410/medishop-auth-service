package com.medishop.portal.repository;

import com.medishop.portal.entity.Address;
import com.medishop.portal.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findByUser(User user);
}
