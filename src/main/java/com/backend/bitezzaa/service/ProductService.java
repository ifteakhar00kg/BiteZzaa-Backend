package com.backend.bitezzaa.service;

import com.backend.bitezzaa.dto.CategoryResponse;
import com.backend.bitezzaa.dto.ProductResponse;
import com.backend.bitezzaa.entity.Product;
import com.backend.bitezzaa.enums.ProductKind;
import com.backend.bitezzaa.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<ProductResponse> getFeaturedProducts() {
        return productRepository.findByIsFeaturedTrueAndIsAvailableTrue().stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByKind(String kind) {
        ProductKind productKind = ProductKind.valueOf(kind.toUpperCase());
        return productRepository.findByKindAndIsAvailableTrue(productKind).stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductBySlug(String slug) {
        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Product not found with slug: " + slug));
        return mapToProductResponse(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> searchProducts(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getFeaturedProducts();
        }
        return productRepository.searchProductsByFuzzyText(query).stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    private ProductResponse mapToProductResponse(Product product) {
        CategoryResponse categoryDto = CategoryResponse.builder()
                .id(product.getCategory().getId())
                .kind(product.getCategory().getKind().name())
                .slug(product.getCategory().getSlug())
                .name(product.getCategory().getName())
                .sortOrder(product.getCategory().getSortOrder())
                .build();

        return ProductResponse.builder()
                .id(product.getId())
                .kind(product.getKind().name())
                .category(categoryDto)
                .slug(product.getSlug())
                .name(product.getName())
                .description(product.getDescription())
                .ingredients(product.getIngredients())
                .priceBdt(product.getPriceBdt())
                .imageUrl(product.getImageUrl())
                .tags(product.getTags())
                .isFeatured(product.isFeatured())
                .isAvailable(product.isAvailable())
                .variants(product.getVariants())
                .build();
    }
}