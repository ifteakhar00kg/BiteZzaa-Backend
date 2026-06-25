package com.backend.bitezzaa.repository;

import com.backend.bitezzaa.entity.Address;
import com.backend.bitezzaa.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface AddressRepository extends JpaRepository<Address, UUID> {
    List<Address> findByUser(AppUser user);
}