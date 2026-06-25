package com.backend.bitezzaa.repository;

import com.backend.bitezzaa.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<AppUser, UUID> {
    Optional<AppUser> findByEmail(String email);
    Optional<AppUser> findByReferralCode(String referralCode);
    Optional<AppUser> findByPhone(String phone);
    boolean existsByEmail(String email);
}