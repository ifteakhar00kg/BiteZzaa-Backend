package com.backend.bitezzaa.entity;

import com.backend.bitezzaa.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(name = "order_number", nullable = false, unique = true)
    private String orderNumber; // e.g., BZ-100234

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PENDING;

    @Column(name = "subtotal_bdt", nullable = false)
    private BigDecimal subtotalBdt;

    @Column(name = "delivery_fee_bdt", nullable = false)
    private BigDecimal deliveryFeeBdt;

    @Column(name = "discount_bdt", nullable = false)
    private BigDecimal discountBdt = BigDecimal.ZERO;

    @Column(name = "total_bdt", nullable = false)
    private BigDecimal totalBdt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "address_snapshot", columnDefinition = "jsonb", nullable = false)
    private String addressSnapshot; // টেক্সট বা JSON আকারে অ্যাড্রেস স্ন্যাপশট

    @Column(columnDefinition = "TEXT")
    private String notes;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}