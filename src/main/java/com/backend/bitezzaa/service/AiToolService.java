package com.backend.bitezzaa.service;

import com.backend.bitezzaa.entity.Order;
import com.backend.bitezzaa.entity.Product;
import com.backend.bitezzaa.repository.OrderRepository;
import com.backend.bitezzaa.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;
import java.util.function.Function;

@Configuration
@RequiredArgsConstructor
public class AiToolService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Bean
    public Function<String, List<Product>> searchProductsTool() {
        return productRepository::searchProductsByFuzzyText;
    }

    @Bean
    public Function<String, String> getOrderTrackingTool() {
        return orderNumber -> orderRepository.findByOrderNumber(orderNumber)
                .map(order -> "Order Status: " + order.getStatus().name() + ", Total: " + order.getTotalBdt() + " BDT")
                .orElse("Order not found with number: " + orderNumber);
    }
}