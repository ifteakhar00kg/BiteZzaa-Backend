package com.backend.bitezzaa.repository;

import com.backend.bitezzaa.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional; // 🎯 এটি ইমপোর্ট করতে হবে
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    Optional<Order> findByOrderNumber(String orderNumber);

    @Query("SELECT o FROM Order o WHERE o.user.id = :userId AND o.createdAt >= :cutoffDate ORDER BY o.createdAt DESC")
    List<Order> findActiveOrdersByUser(@Param("userId") UUID userId, @Param("cutoffDate") LocalDateTime cutoffDate);

    @Modifying
    @Query("DELETE FROM Order o WHERE o.createdAt < :cutoffDate")
    int deleteOldOrders(@Param("cutoffDate") LocalDateTime cutoffDate);
}