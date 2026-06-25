package com.backend.bitezzaa.controller;

import com.backend.bitezzaa.entity.Order;
import com.backend.bitezzaa.entity.AppUser;
import com.backend.bitezzaa.repository.UserRepository;
import com.backend.bitezzaa.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository; // 🎯 ইউজার আইডি বের করার জন্য এটি যুক্ত করো

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders(@AuthenticationPrincipal String email) {
        // 🎯 ১. টোকেন থেকে আসা ইমেইল দিয়ে ডাটাবেজ থেকে ইউজারের অরিজিনাল UUID বের করা হলো
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Authenticated user profile not found in database"));

        // 🎯 ২. এখন ইউজারের সেই সঠিক UUID পাস করে সার্ভিস থেকে গত ৩০ দিনের অর্ডার লিস্ট নিয়ে আসা হলো
        List<Order> userOrders = orderService.getUserOrders(user.getId());

        return ResponseEntity.ok(userOrders);
    }
}