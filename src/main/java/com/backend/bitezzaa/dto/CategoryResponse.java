package com.backend.bitezzaa.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class CategoryResponse {
    private UUID id;
    private String kind;
    private String slug;
    private String name;
    private Integer sortOrder;
}