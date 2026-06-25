package com.backend.bitezzaa.dto;

import lombok.Data;

@Data
public class ProfileUpdateRequest {
    private String fullName;
    private String phone;
    private String avatarUrl;
}