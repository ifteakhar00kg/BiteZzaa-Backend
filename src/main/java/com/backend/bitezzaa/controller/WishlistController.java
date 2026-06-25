package com.backend.bitezzaa.controller;

import com.backend.bitezzaa.dto.ProductResponse;
import com.backend.bitezzaa.dto.CategoryResponse;
import com.backend.bitezzaa.entity.AppUser;
import com.backend.bitezzaa.entity.Product;
import com.backend.bitezzaa.entity.Wishlist;
import com.backend.bitezzaa.repository.UserRepository;
import com.backend.bitezzaa.repository.ProductRepository;
import com.backend.bitezzaa.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class WishlistController {

    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getUserWishlist(@AuthenticationPrincipal String email) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Wishlist> wishlists = wishlistRepository.findByUser(user);

        List<ProductResponse> response = wishlists.stream().map(wish -> {
            var product = wish.getProduct();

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
        }).collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/toggle/{productId}")
    public ResponseEntity<?> toggleWishlist(@PathVariable String productId, @AuthenticationPrincipal String email) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = null;

        // ১. প্রথমে সরাসরি UUID দিয়ে খোঁজার চেষ্টা করবে
        try {
            java.util.UUID uuid = java.util.UUID.fromString(productId);
            product = productRepository.findById(uuid).orElse(null);
        } catch (IllegalArgumentException e) {
            // UUID না হলে নিচে স্লাগ ম্যাচিংয়ে যাবে
        }

        // ২. যদি UUID দিয়ে না পাওয়া যায়, তবে ফ্রন্টঅ্যান্ডের পাঠানো আসল স্লাগ দিয়ে খুঁজবে
        if (product == null) {
            product = productRepository.findBySlug(productId).orElse(null);
        }

        // ৩. যদি তাও না পাওয়া যায় এবং আইডির শুরুতে "prod-" থাকে, তবে "prod-" বাদ দিয়ে ক্লিন স্লাগ দিয়ে খুঁজবে
        if (product == null && productId.startsWith("prod-")) {
            String cleanSlug = productId.substring(5); // "prod-" কেটে বাদ দেওয়া হলো
            product = productRepository.findBySlug(cleanSlug).orElse(null);
        }

        // ৪. যদি কোনোভাবেই না পাওয়া যায়, তবে ডাটাবেজের সমস্ত প্রোডাক্টের সাথে ডাইনামিক ফিল্টার করবে
        if (product == null) {
            product = productRepository.findAll().stream()
                    .filter(p -> p.getId().toString().equals(productId)
                            || p.getSlug().equalsIgnoreCase(productId)
                            || (productId.startsWith("prod-") && p.getSlug().equalsIgnoreCase(productId.substring(5))))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Product not found with identifier: " + productId));
        }

        final Product finalProduct = product;
        Optional<Wishlist> existingWish = wishlistRepository.findAll().stream()
                .filter(w -> w.getUser().getId().equals(user.getId()) && w.getProduct().getId().equals(finalProduct.getId()))
                .findFirst();

        boolean isWishlisted;
        if (existingWish.isPresent()) {
            wishlistRepository.delete(existingWish.get());
            isWishlisted = false;
        } else {
            Wishlist newWish = Wishlist.builder()
                    .user(user)
                    .product(finalProduct)
                    .build();
            wishlistRepository.save(newWish);
            isWishlisted = true;
        }

        return ResponseEntity.ok(Map.of("isWishlisted", isWishlisted));
    }
}