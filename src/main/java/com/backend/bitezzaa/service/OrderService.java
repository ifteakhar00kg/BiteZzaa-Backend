package com.backend.bitezzaa.service;

import com.backend.bitezzaa.dto.OrderRequest;
import com.backend.bitezzaa.dto.OrderResponse;
import com.backend.bitezzaa.entity.*;
import com.backend.bitezzaa.enums.OrderStatus;
import com.backend.bitezzaa.enums.PaymentMethod;
import com.backend.bitezzaa.enums.PaymentStatus;
import com.backend.bitezzaa.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled; // 🎯 সিডিউলারের জন্য
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final CouponRepository couponRepository;
    private final LoyaltyAccountRepository loyaltyAccountRepository;
    private final UserRepository userRepository;

    /**
     * 🎯 নির্দিষ্ট ইউজারের শুধু গত ৩০ দিনের লাইভ অর্ডার নিয়ে আসার মেথড
     */
    public List<Order> getUserOrders(UUID userId) {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        return orderRepository.findActiveOrdersByUser(userId, thirtyDaysAgo);
    }

    /**
     * 🎯 অটোমেটিক ক্লিনআপ সিডিউলার (প্রতিদিন রাত ১২টায় অটো-রান হবে)
     * ৩০ দিনের পুরনো অর্ডার ডাটাবেস থেকে স্থায়ীভাবে মুছে দেবে (Hard Delete)
     */
    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional
    public void autoCleanOldOrders() {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        int deletedCount = orderRepository.deleteOldOrders(thirtyDaysAgo);
        System.out.println(">>> [BiteZzaa Cleanup] " + deletedCount + " orders older than 30 days deleted automatically. <<<");
    }

    @Transactional
    public OrderResponse placeOrder(String email, OrderRequest request) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Cart is empty"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cannot place order with an empty cart");
        }

        Address address = addressRepository.findById(request.getAddressId())
                .orElseThrow(() -> new RuntimeException("Delivery address not found"));

        BigDecimal subtotal = cart.getItems().stream()
                .map(item -> item.getUnitPriceBdt().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal discount = BigDecimal.ZERO;

        if (request.getCouponCode() != null && !request.getCouponCode().isBlank()) {
            Coupon coupon = couponRepository.findByCodeAndIsActiveTrue(request.getCouponCode())
                    .orElseThrow(() -> new RuntimeException("Invalid or expired coupon"));

            if (coupon.getExpiresAt().isBefore(LocalDateTime.now()) || coupon.getUsedCount() >= coupon.getMaxUses()) {
                throw new RuntimeException("Coupon has expired or reached max limits");
            }

            if (coupon.getDiscountPercent() != null) {
                discount = subtotal.multiply(BigDecimal.valueOf(coupon.getDiscountPercent())).divide(BigDecimal.valueOf(100));
            } else if (coupon.getDiscountBdt() != null) {
                discount = coupon.getDiscountBdt();
            }
            coupon.setUsedCount(coupon.getUsedCount() + 1);
        }

        if (request.getRedeemPoints() != null && request.getRedeemPoints() > 0) {
            LoyaltyAccount loyalty = loyaltyAccountRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException("Loyalty account not found"));

            if (loyalty.getPointsBalance() < request.getRedeemPoints()) {
                throw new RuntimeException("Insufficient loyalty points");
            }

            BigDecimal pointsDiscount = BigDecimal.valueOf(request.getRedeemPoints());
            discount = discount.add(pointsDiscount);

            loyalty.setPointsBalance(loyalty.getPointsBalance() - request.getRedeemPoints());
        }

        BigDecimal deliveryFee = BigDecimal.valueOf(60);
        BigDecimal total = subtotal.subtract(discount).add(deliveryFee);
        if (total.compareTo(BigDecimal.ZERO) < 0) total = BigDecimal.ZERO;

        String orderNumber = "BZ-" + System.currentTimeMillis() / 1000;

        String addressSnapshot = String.format("%s, %s, Phone: %s", address.getAddressLine(), address.getCity(), address.getPhone());

        Order order = Order.builder()
                .user(user)
                .orderNumber(orderNumber)
                .status(OrderStatus.PENDING)
                .subtotalBdt(subtotal)
                .deliveryFeeBdt(deliveryFee)
                .discountBdt(discount)
                .totalBdt(total)
                .addressSnapshot(addressSnapshot)
                .notes(request.getNotes())
                .build();

        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(cartItem.getProduct())
                    .nameSnapshot(cartItem.getProduct().getName())
                    .unitPriceBdt(cartItem.getUnitPriceBdt())
                    .quantity(cartItem.getQuantity())
                    .variantLabel(cartItem.getVariantLabel())
                    .build();
            order.getItems().add(orderItem);
        }

        PaymentMethod method = PaymentMethod.valueOf(request.getPaymentMethod().toUpperCase());
        Payment payment = Payment.builder()
                .order(order)
                .method(method)
                .status(PaymentStatus.PENDING)
                .amountBdt(total)
                .bkashNumber(request.getBkashNumber())
                .build();

        Order savedOrder = orderRepository.save(order);

        cart.getItems().clear();
        cartRepository.save(cart);

        return OrderResponse.builder()
                .orderId(savedOrder.getId())
                .orderNumber(savedOrder.getOrderNumber())
                .status(savedOrder.getStatus().name())
                .subtotal(subtotal)
                .discount(discount)
                .deliveryFee(deliveryFee)
                .total(total)
                .paymentStatus(payment.getStatus().name())
                .build();
    }
}