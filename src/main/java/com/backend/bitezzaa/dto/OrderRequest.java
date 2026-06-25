package com.backend.bitezzaa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

@Getter
@Setter
public class OrderRequest {
    @NotNull
    private UUID addressId;

    @NotBlank
    private String paymentMethod;

    private String couponCode;
    private Integer redeemPoints;
    private String notes;
    private String bkashNumber;
}