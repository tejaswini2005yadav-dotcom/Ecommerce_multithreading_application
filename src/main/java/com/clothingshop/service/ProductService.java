package com.clothingshop.service;

import com.clothingshop.model.Product;
import com.clothingshop.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service layer — contains business logic.
 * Sits between the Controller (API) and Repository (Database).
 */
@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository; // Spring injects this automatically

    /**
     * Returns all products from the database.
     */
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    /**
     * Search products by name (partial, case-insensitive).
     * e.g. "shirt" matches "Men's Casual Shirt", "Striped Shirt", etc.
     */
    public List<Product> searchByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    /**
     * Filter products by category — "Men" or "Women".
     */
    public List<Product> getByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    /**
     * Save a single product to the database (used by data loader).
     */
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }
}
