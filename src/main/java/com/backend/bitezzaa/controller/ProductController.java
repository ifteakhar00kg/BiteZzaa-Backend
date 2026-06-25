package com.backend.bitezzaa.controller;

import com.backend.bitezzaa.dto.ProductResponse;
import com.backend.bitezzaa.entity.Category;
import com.backend.bitezzaa.repository.CategoryRepository;
import com.backend.bitezzaa.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductService productService;
    private final CategoryRepository categoryRepository;

    @GetMapping("/products/featured")
    public ResponseEntity<List<ProductResponse>> getFeaturedProducts() {
        return ResponseEntity.ok(productService.getFeaturedProducts());
    }

    @GetMapping("/products")
    public ResponseEntity<List<ProductResponse>> getProductsByKind(@RequestParam String kind) {
        return ResponseEntity.ok(productService.getProductsByKind(kind));
    }

    @GetMapping("/products/{slug}")
    public ResponseEntity<ProductResponse> getProductBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(productService.getProductBySlug(slug));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductResponse>> searchProducts(@RequestParam String q) {
        return ResponseEntity.ok(productService.searchProducts(q));
    }

    // 🎯 এই নতুন এন্ডপয়েন্টটি ড্রপডাউনের জন্য ক্যাটাগরি লিস্ট সাপ্লাই করবে
    @GetMapping("/products/categories")
    public ResponseEntity<List<Category>> getAllCategories() {
        return ResponseEntity.ok(categoryRepository.findAll());
    }
}