package com.backend.bitezzaa.service;

import com.backend.bitezzaa.dto.CartItemRequest;
import com.backend.bitezzaa.dto.CartItemResponse;
import com.backend.bitezzaa.dto.CartResponse;
import com.backend.bitezzaa.entity.Cart;
import com.backend.bitezzaa.entity.CartItem;
import com.backend.bitezzaa.entity.Product;
import com.backend.bitezzaa.entity.AppUser;
import com.backend.bitezzaa.repository.CartRepository;
import com.backend.bitezzaa.repository.ProductRepository;
import com.backend.bitezzaa.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public Cart getOrCreateCartForUser(String email) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return cartRepository.findByUserId(user.getId())
                .orElseGet(() -> cartRepository.save(Cart.builder().user(user).items(new ArrayList<>()).build()));
    }

    @Transactional(readOnly = true)
    public CartResponse getCartResponse(String email) {
        Cart cart = getOrCreateCartForUser(email);
        return mapToCartResponse(cart);
    }

    @Transactional
    public CartResponse addItemToCart(String email, CartItemRequest request) {
        Cart cart = getOrCreateCartForUser(email);
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        BigDecimal currentPrice = product.getPriceBdt();

        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(product.getId())
                        && ((item.getVariantLabel() == null && request.getVariantLabel() == null)
                        || (item.getVariantLabel() != null && item.getVariantLabel().equals(request.getVariantLabel()))))
                .findFirst();

        if (existingItem.isPresent()) {
            existingItem.get().setQuantity(existingItem.get().getQuantity() + request.getQuantity());
        } else {
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(request.getQuantity())
                    .variantLabel(request.getVariantLabel())
                    .unitPriceBdt(currentPrice) // Snapshot Price
                    .build();
            cart.getItems().add(newItem);
        }

        Cart savedCart = cartRepository.save(cart);
        return mapToCartResponse(savedCart);
    }

    @Transactional
    public CartResponse updateItemQuantity(String email, UUID cartItemId, int quantity) {
        Cart cart = getOrCreateCartForUser(email);

        CartItem cartItem = cart.getItems().stream()
                .filter(item -> item.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        if (quantity <= 0) {
            cart.getItems().remove(cartItem);
        } else {
            cartItem.setQuantity(quantity);
        }

        Cart savedCart = cartRepository.save(cart);
        return mapToCartResponse(savedCart);
    }

    @Transactional
    public CartResponse removeItemFromCart(String email, UUID cartItemId) {
        Cart cart = getOrCreateCartForUser(email);
        cart.getItems().removeIf(item -> item.getId().equals(cartItemId));
        Cart savedCart = cartRepository.save(cart);
        return mapToCartResponse(savedCart);
    }

    @Transactional
    public CartResponse mergeGuestCart(String email, List<CartItemRequest> guestItems) {
        CartResponse response = getCartResponse(email);
        for (CartItemRequest item : guestItems) {
            addItemToCart(email, item);
        }
        return getCartResponse(email);
    }

    private CartResponse mapToCartResponse(Cart cart) {
        List<CartItemResponse> itemResponses = cart.getItems().stream().map(item -> {
            BigDecimal subTotal = item.getUnitPriceBdt().multiply(BigDecimal.valueOf(item.getQuantity()));
            return CartItemResponse.builder()
                    .id(item.getId())
                    .productId(item.getProduct().getId())
                    .productName(item.getProduct().getName())
                    .productImageUrl(item.getProduct().getImageUrl())
                    .quantity(item.getQuantity())
                    .variantLabel(item.getVariantLabel())
                    .unitPriceBdt(item.getUnitPriceBdt())
                    .subTotalBdt(subTotal)
                    .build();
        }).collect(Collectors.toList());

        BigDecimal total = itemResponses.stream()
                .map(CartItemResponse::getSubTotalBdt)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartResponse.builder()
                .id(cart.getId())
                .items(itemResponses)
                .cartTotalBdt(total)
                .build();
    }
}