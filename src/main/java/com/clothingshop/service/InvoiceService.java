package com.clothingshop.service;

import com.clothingshop.model.Order;
import com.clothingshop.model.Product;
import com.clothingshop.repository.OrderRepository;
import com.clothingshop.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * Invoice Service — Generates bills for orders
 */
@Service
public class InvoiceService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    /**
     * Generate a detailed invoice for an order
     */
    public Map<String, Object> generateInvoice(String orderId) throws Exception {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new Exception("Order not found: " + orderId));

        Product product = productRepository.findById(order.getProductId())
            .orElseThrow(() -> new Exception("Product not found"));

        Map<String, Object> invoice = new HashMap<>();

        // Bill header
        invoice.put("billNumber", "BILL-" + orderId.substring(orderId.length() - 8).toUpperCase());
        invoice.put("billDate", order.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        invoice.put("orderStatus", order.getStatus());

        // Customer info
        invoice.put("customerId", "CUST-" + System.identityHashCode(orderId));

        // Product details
        Map<String, Object> itemDetails = new HashMap<>();
        itemDetails.put("productName", order.getProductName());
        itemDetails.put("category", product.getCategory());
        itemDetails.put("unitPrice", "$" + String.format("%.2f", order.getPrice()));
        itemDetails.put("quantity", order.getQuantity());
        itemDetails.put("itemTotal", "$" + String.format("%.2f", order.getPrice() * order.getQuantity()));

        invoice.put("items", itemDetails);

        // Pricing breakdown
        double subtotal = order.getPrice() * order.getQuantity();
        double tax = subtotal * 0.18;  // 18% GST
        double total = subtotal + tax;

        invoice.put("subtotal", "$" + String.format("%.2f", subtotal));
        invoice.put("tax", "$" + String.format("%.2f", tax) + " (18% GST)");
        invoice.put("totalAmount", "$" + String.format("%.2f", total));

        // Payment info
        invoice.put("paymentMethod", order.getStatus().equals("PAID") ? "Credit Card" : "Pending");
        invoice.put("paymentStatus", order.getStatus().equals("PAID") ? "✅ Paid" : "⏳ Pending");

        // Shipping info
        if (order.getStatus().equals("SHIPPED")) {
            invoice.put("shippingStatus", "🚚 In Transit");
            invoice.put("estimatedDelivery", order.getUpdatedAt().plusDays(3).format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        } else if (order.getStatus().equals("REJECTED")) {
            invoice.put("shippingStatus", "❌ Cancelled");
            invoice.put("cancelReason", order.getRejectionReason());
        } else {
            invoice.put("shippingStatus", "⏳ Processing");
        }

        // Processing info
        invoice.put("processedBy", order.getProcessedByThread() != null ? 
            order.getProcessedByThread() : "Not yet processed");
        invoice.put("processedAt", order.getUpdatedAt() != null ? 
            order.getUpdatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : 
            "Pending");

        // Footer
        invoice.put("storeName", "DRAPE — Multithreaded Order Processing System");
        invoice.put("storeEmail", "support@drape.com");
        invoice.put("storePhone", "+1-800-DRAPE-01");

        return invoice;
    }

    /**
     * Get all bills/invoices
     */
    public Map<String, Object> getAllInvoices() {
        Map<String, Object> result = new HashMap<>();
        result.put("totalOrders", orderRepository.count());
        result.put("paidOrders", orderRepository.findByStatus("PAID").size());
        result.put("shippedOrders", orderRepository.findByStatus("SHIPPED").size());
        result.put("rejectedOrders", orderRepository.findByStatus("REJECTED").size());
        result.put("pendingOrders", orderRepository.findByStatus("PENDING").size());
        return result;
    }
}
