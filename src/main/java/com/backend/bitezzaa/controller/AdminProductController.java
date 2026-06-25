package com.backend.bitezzaa.controller;

import com.backend.bitezzaa.entity.Product;
import com.backend.bitezzaa.entity.Category;
import com.backend.bitezzaa.enums.ProductKind;
import com.backend.bitezzaa.repository.ProductRepository;
import com.backend.bitezzaa.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminProductController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private static final String MASTER_KEY = "bitezzaaadmin2026";

    private boolean isNotAuthorized(String clientKey) {
        return clientKey == null || !clientKey.equals(MASTER_KEY);
    }

    @PostMapping
    public ResponseEntity<?> createProduct(
            @RequestHeader(value = "X-Admin-Secret", required = false) String secretKey,
            @RequestBody Map<String, Object> payload) {
        if (isNotAuthorized(secretKey)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Invalid Master Key"));
        }
        return saveOrUpdateProduct(null, payload);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(
            @PathVariable UUID id,
            @RequestHeader(value = "X-Admin-Secret", required = false) String secretKey,
            @RequestBody Map<String, Object> payload) {
        if (isNotAuthorized(secretKey)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Invalid Master Key"));
        }
        return saveOrUpdateProduct(id, payload);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(
            @PathVariable UUID id,
            @RequestHeader(value = "X-Admin-Secret", required = false) String secretKey) {
        if (isNotAuthorized(secretKey)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", "Invalid Master Key"));
        }
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        productRepository.delete(product);
        return ResponseEntity.ok(Map.of("message", "Product deleted successfully"));
    }

    private ResponseEntity<?> saveOrUpdateProduct(UUID id, Map<String, Object> payload) {
        String name = (String) payload.get("name");
        String slug = (String) payload.get("slug");
        String kindStr = (String) payload.get("kind");
        String categoryIdStr = (String) payload.get("categoryId");
        String description = (String) payload.get("description");
        String imageUrl = (String) payload.get("imageUrl");
        String tagline = (String) payload.get("tagline");
        Number priceNum = (Number) payload.get("priceBdt");
        Boolean isAvailable = (Boolean) payload.get("isAvailable");
        Boolean isFeatured = (Boolean) payload.get("isFeatured");
        List<String> ingredients = (List<String>) payload.get("ingredients");
        List<String> tags = (List<String>) payload.get("tags");
        String variantsJson = (String) payload.get("variants");

        Category category = categoryRepository.findById(UUID.fromString(categoryIdStr))
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Product.ProductBuilder builder = Product.builder()
                .name(name)
                .slug(slug)
                .kind(ProductKind.valueOf(kindStr.toUpperCase()))
                .category(category)
                .tagline(tagline)
                .description(description)
                .priceBdt(BigDecimal.valueOf(priceNum.doubleValue()))
                .imageUrl(imageUrl)
                .ingredients(ingredients)
                .tags(tags)
                .isAvailable(isAvailable != null ? isAvailable : true)
                .isFeatured(isFeatured != null ? isFeatured : false)
                .variants(variantsJson);

        if (id != null) {
            builder.id(id);
        }

        Product saved = productRepository.save(builder.build());
        return ResponseEntity.ok(saved);
    }
}