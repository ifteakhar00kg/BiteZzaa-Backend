package com.backend.bitezzaa.repository;

import com.backend.bitezzaa.entity.LoyaltyAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface LoyaltyAccountRepository extends JpaRepository<LoyaltyAccount, UUID> {
    Optional<LoyaltyAccount> findByUserId(UUID userId); // 🎯 এই লাইনটি নিশ্চিত করো
}