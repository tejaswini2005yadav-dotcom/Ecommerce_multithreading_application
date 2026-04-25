package com.clothingshop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Clothing Shop Spring Boot application.
 * @SpringBootApplication enables auto-configuration, component scanning, etc.
 */
@SpringBootApplication
public class ClothingShopApplication {
    public static void main(String[] args) {
        SpringApplication.run(ClothingShopApplication.class, args);
    }
}
