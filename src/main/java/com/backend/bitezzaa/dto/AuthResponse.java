package com.backend.bitezzaa.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String accessToken;
    private String userId;
    private String email;
    private String fullName;
    private String phone;
    private String role;
    private String message;

    @JsonProperty("avatar_url")
    private String avatarUrl;
}