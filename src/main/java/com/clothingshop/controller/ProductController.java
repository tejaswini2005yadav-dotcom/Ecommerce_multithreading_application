package com.clothingshop.controller;

import com.clothingshop.model.Product;
import com.clothingshop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller — exposes HTTP endpoints for the frontend.
 *
 * @CrossOrigin allows the HTML frontend (different port) to call these APIs.
 * @RestController = @Controller + @ResponseBody (auto-converts to JSON)
 * @RequestMapping sets the base URL: /api/products
 */
@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")   // Allow requests from any origin (frontend HTML files)
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * GET /api/products
     * Returns all products in the database.
     *
     * Example: GET http://localhost:8080/api/products
     */
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    /**
     * GET /api/products/search?name=shirt
     * Search products by name (partial, case-insensitive).
     *
     * Example: GET http://localhost:8080/api/products/search?name=shirt
     */
    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam String name) {
        List<Product> products = productService.searchByName(name);
        return ResponseEntity.ok(products);
    }

    /**
     * GET /api/products/category?type=Men
     * Filter products by category: "Men" or "Women".
     *
     * Example: GET http://localhost:8080/api/products/category?type=Women
     */
    @GetMapping("/category")
    public ResponseEntity<List<Product>> getByCategory(@RequestParam String type) {
        List<Product> products = productService.getByCategory(type);
        return ResponseEntity.ok(products);
    }
}
