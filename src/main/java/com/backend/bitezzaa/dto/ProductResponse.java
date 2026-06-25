package com.backend.bitezzaa.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class ProductResponse {
    private UUID id;
    private String kind;
    private CategoryResponse category;
    private String slug;
    private String name;
    private String description;
    private List<String> ingredients;
    private BigDecimal priceBdt;
    private String imageUrl;
    private List<String> tags;
    private boolean isFeatured;
    private boolean isAvailable;
    private String variants;
}