package com.clothingshop.controller;

import com.clothingshop.service.InvoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Invoice Controller — REST endpoints for bills and invoices
 *
 * Endpoints:
 *   GET /api/invoices/{orderId}  → Get bill for specific order
 *   GET /api/invoices/summary    → Get billing summary
 */
@RestController
@RequestMapping("/api/invoices")
@CrossOrigin(origins = "*")
public class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    /**
     * GET /api/invoices/{orderId}
     * Get detailed invoice/bill for a specific order
     *
     * Example: GET http://localhost:8080/api/invoices/69eb3d939b1de6396d6b3e83
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<?> getInvoice(@PathVariable String orderId) {
        try {
            Map<String, Object> invoice = invoiceService.generateInvoice(orderId);
            return ResponseEntity.ok(invoice);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * GET /api/invoices/summary
     * Get billing summary — total orders, paid, shipped, etc.
     *
     * Example: GET http://localhost:8080/api/invoices/summary
     */
    @GetMapping("/summary/all")
    public ResponseEntity<Map<String, Object>> getBillingSummary() {
        return ResponseEntity.ok(invoiceService.getAllInvoices());
    }
}
