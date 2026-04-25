package com.clothingshop.repository;

import com.clothingshop.model.Order;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for the "orders" MongoDB collection.
 * Spring Data auto-implements all query methods.
 */
@Repository
public interface OrderRepository extends MongoRepository<Order, String> {

    // Get all orders for a specific product
    List<Order> findByProductId(String productId);

    // Get all orders with a specific status (e.g. "PENDING", "PAID", "SHIPPED")
    List<Order> findByStatus(String status);

    // Get orders sorted by newest first (Spring Data parses method name)
    List<Order> findAllByOrderByCreatedAtDesc();
}
