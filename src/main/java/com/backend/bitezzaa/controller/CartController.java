package com.backend.bitezzaa.controller;

import com.backend.bitezzaa.dto.CartItemRequest;
import com.backend.bitezzaa.dto.CartResponse;
import com.backend.bitezzaa.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartResponse> getCart(@AuthenticationPrincipal String email) {
        return ResponseEntity.ok(cartService.getCartResponse(email));
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItemToCart(@AuthenticationPrincipal String email,
                                                      @Valid @RequestBody CartItemRequest request) {
        return ResponseEntity.ok(cartService.addItemToCart(email, request));
    }

    @PatchMapping("/items/{id}")
    public ResponseEntity<CartResponse> updateItemQuantity(@AuthenticationPrincipal String email,
                                                           @PathVariable UUID id,
                                                           @RequestParam int quantity) {
        return ResponseEntity.ok(cartService.updateItemQuantity(email, id, quantity));
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<CartResponse> removeItemFromCart(@AuthenticationPrincipal String email,
                                                           @PathVariable UUID id) {
        return ResponseEntity.ok(cartService.removeItemFromCart(email, id));
    }

    @PostMapping("/merge")
    public ResponseEntity<CartResponse> mergeCart(@AuthenticationPrincipal String email,
                                                  @RequestBody List<CartItemRequest> guestItems) {
        return ResponseEntity.ok(cartService.mergeGuestCart(email, guestItems));
    }
}