package com.clothingshop.repository;

import com.clothingshop.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for the "products" MongoDB collection.
 */
@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

    // Search by name (case-insensitive, partial match)
    List<Product> findByNameContainingIgnoreCase(String name);

    // Filter by category: "Men" or "Women"
    List<Product> findByCategory(String category);

    // Find products that still have stock available (stock > 0)
    List<Product> findByStockGreaterThan(int stock);
}
