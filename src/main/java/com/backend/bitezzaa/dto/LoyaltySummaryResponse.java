package com.backend.bitezzaa.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoyaltySummaryResponse {
    private AccountInfo account;
    private List<?> ledger; // তোমার LoyaltyLedger এন্টিটি বা ডিটিও লিস্ট
    private double pointValueBdt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AccountInfo {
        private int points_balance;
        private int lifetime_points;
        private String tier;
    }
}