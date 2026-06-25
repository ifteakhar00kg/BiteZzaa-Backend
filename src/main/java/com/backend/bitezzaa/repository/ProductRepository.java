package com.backend.bitezzaa.repository;

import com.backend.bitezzaa.entity.Product;
import com.backend.bitezzaa.enums.ProductKind;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {
    Optional<Product> findBySlug(String slug);
    List<Product> findByKindAndIsAvailableTrue(ProductKind kind);
    List<Product> findByIsFeaturedTrueAndIsAvailableTrue();

    @Query(value = "SELECT * FROM products p WHERE p.is_available = true AND (p.name ILIKE %:query% OR p.description ILIKE %:query%)", nativeQuery = true)
    List<Product> searchProductsByFuzzyText(@Param("query") String query);
}