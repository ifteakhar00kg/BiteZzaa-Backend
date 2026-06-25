package com.backend.bitezzaa.controller;

import com.backend.bitezzaa.dto.LoyaltySummaryResponse;
import com.backend.bitezzaa.entity.AppUser;
import com.backend.bitezzaa.entity.LoyaltyAccount;
import com.backend.bitezzaa.repository.UserRepository;
import com.backend.bitezzaa.repository.LoyaltyAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;

@RestController
@RequestMapping("/api/loyalty")
@RequiredArgsConstructor
public class LoyaltyController {

    private final UserRepository userRepository;
    private final LoyaltyAccountRepository loyaltyAccountRepository;

    @GetMapping("/summary")
    public ResponseEntity<LoyaltySummaryResponse> getLoyaltySummary(@AuthenticationPrincipal String email) {
        // ১. টোকেনের ইমেইল দিয়ে ইউজার আইডি বের করা হলো
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // ২. ডাটাবেজ থেকে ইউজারের লয়্যালটি অ্যাকাউন্ট নিয়ে আসা হলো (না থাকলে ডিফল্ট ক্রিয়েট হবে)
        LoyaltyAccount account = loyaltyAccountRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    LoyaltyAccount newAcc = new LoyaltyAccount();
                    newAcc.setUser(user);
                    newAcc.setPointsBalance(0);
                    newAcc.setLifetimePoints(0);
                    newAcc.setTier(com.backend.bitezzaa.enums.LoyaltyTier.BRONZE);
                    return loyaltyAccountRepository.save(newAcc);
                });

        // ৩. ফ্রন্টঅ্যান্ডের সাপেক্ষে DTO ম্যাপিং করা হলো
        LoyaltySummaryResponse.AccountInfo accountInfo = LoyaltySummaryResponse.AccountInfo.builder()
                .points_balance(account.getPointsBalance())
                .lifetime_points(account.getLifetimePoints())
                .tier(account.getTier().name())
                .build();

        LoyaltySummaryResponse response = LoyaltySummaryResponse.builder()
                .account(accountInfo)
                .ledger(new ArrayList<>()) // লেজার অ্যাক্টিভিটি হিস্টোরি খালি অ্যারে দেওয়া হলো
                .pointValueBdt(0.5)
                .build();

        return ResponseEntity.ok(response);
    }
}