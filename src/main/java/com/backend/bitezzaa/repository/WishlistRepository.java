package com.backend.bitezzaa.repository;

import com.backend.bitezzaa.entity.Wishlist;
import com.backend.bitezzaa.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, UUID> {
    // 🎯 ইউজারের অবজেক্ট দিয়ে ডাটাবেজ থেকে তার সব উইশলিস্ট রো তুলে আনার কুয়েরি
    List<Wishlist> findByUser(AppUser user);
}