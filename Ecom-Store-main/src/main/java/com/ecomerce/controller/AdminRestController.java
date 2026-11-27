package com.ecomerce.controller;

import java.time.Month;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.ecomerce.dto.OrderResponseDTO;
import com.ecomerce.dto.ProductResponseDTO;
import com.ecomerce.dto.UserResponseDTO;
import com.ecomerce.model.Product;
import com.ecomerce.model.ProductOrder;
import com.ecomerce.model.UserDtls;
import com.ecomerce.service.OrderService;
import com.ecomerce.service.ProductService;
import com.ecomerce.service.UserService;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminRestController {

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderService orderService;

    // ✅ 1. Dashboard Summary
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboardSummary() {
        List<UserDtls> users = userService.getAllUsers("ROLE_USER");
        List<Product> products = productService.getAllProducts();
        List<ProductOrder> orders = orderService.getAllOrders();

        double totalRevenue = orders.stream()
                .filter(o -> "Delivered".equalsIgnoreCase(o.getStatus()))
                .mapToDouble(o -> o.getPrice() * o.getQuantity())
                .sum();

        Map<String, Object> summary = Map.of(
                "totalUsers", users.size(),
                "totalProducts", products.size(),
                "totalOrders", orders.size(),
                "totalRevenue", totalRevenue
        );

        return ResponseEntity.ok(summary);
    }

    // ✅ 2. All Users
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        List<UserResponseDTO> users = userService.getAllUsers("ROLE_USER").stream()
                .map(u -> UserResponseDTO.builder()
                        .id(u.getId())
                        .name(u.getName())
                        .email(u.getEmail())
                        .role(u.getRole())
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    // ✅ 3. Enable/Disable User
    @PutMapping("/users/{id}/status")
    public ResponseEntity<?> updateUserStatus(@PathVariable Integer id, @RequestParam Boolean active) {
        Boolean updated = userService.updateUserAccountStatus(active, id);
        if (updated) {
            return ResponseEntity.ok(Map.of("message", "User status updated successfully"));
        } else {
            return ResponseEntity.status(404).body(Map.of("error", "User not found"));
        }
    }

    // ✅ 4. All Orders
    @GetMapping("/orders")
    public ResponseEntity<?> getAllOrders() {
        List<OrderResponseDTO> orders = orderService.getAllOrders().stream()
                .map(OrderResponseDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(orders);
    }

    // ✅ 5. Orders by Status
    @GetMapping("/orders/status/{status}")
    public ResponseEntity<?> getOrdersByStatus(@PathVariable String status) {
        List<OrderResponseDTO> filtered = orderService.getAllOrders().stream()
                .filter(o -> o.getStatus().equalsIgnoreCase(status))
                .map(OrderResponseDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(filtered);
    }

    // ✅ 6. Low Stock Products
    @GetMapping("/products/low-stock")
    public ResponseEntity<?> getLowStockProducts() {
        List<ProductResponseDTO> lowStock = productService.getAllProducts().stream()
                .filter(p -> p.getStock() < 10)
                .map(ProductResponseDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(lowStock);
    }

    // ✅ 7. Trending Products
    @GetMapping("/products/trending")
    public ResponseEntity<?> getTrendingProducts() {
        Map<Integer, Long> productSales = orderService.getAllOrders().stream()
                .filter(o -> "Delivered".equalsIgnoreCase(o.getStatus()) && o.getProduct() != null)
                .collect(Collectors.groupingBy(o -> o.getProduct().getId(), Collectors.counting()));

        List<ProductResponseDTO> trending = productService.getAllProducts().stream()
                .filter(p -> productSales.containsKey(p.getId()))
                .sorted((a, b) -> productSales.get(b.getId()).compareTo(productSales.get(a.getId())))
                .limit(5)
                .map(ProductResponseDTO::fromEntity)
                .collect(Collectors.toList());

        return ResponseEntity.ok(trending);
    }

    // ✅ 8. Category Summary
    @GetMapping("/categories/summary")
    public ResponseEntity<?> getCategorySummary() {
        Map<String, Long> categoryCount = productService.getAllProducts().stream()
                .collect(Collectors.groupingBy(Product::getCategory, Collectors.counting()));

        return ResponseEntity.ok(categoryCount);
    }

    // ✅ 9. Monthly Revenue Chart
    @GetMapping("/analytics/revenue/monthly")
    public ResponseEntity<?> getMonthlyRevenue() {
        List<ProductOrder> orders = orderService.getAllOrders();

        Map<String, Double> monthlyRevenue = orders.stream()
                .filter(o -> "Delivered".equalsIgnoreCase(o.getStatus()) && o.getOrderDate() != null)
                .collect(Collectors.groupingBy(
                        o -> o.getOrderDate().getMonth().name(),
                        Collectors.summingDouble(o -> o.getPrice() * o.getQuantity())
                ));

        return ResponseEntity.ok(monthlyRevenue);
    }

    // ✅ 10. Sales Report
    @GetMapping("/sales/report")
    public ResponseEntity<?> getSalesReport() {
        List<ProductOrder> orders = orderService.getAllOrders();

        long delivered = orders.stream().filter(o -> "Delivered".equalsIgnoreCase(o.getStatus())).count();
        long cancelled = orders.stream().filter(o -> "Cancelled".equalsIgnoreCase(o.getStatus())).count();
        long pending = orders.stream().filter(o -> !"Delivered".equalsIgnoreCase(o.getStatus()) &&
                                                   !"Cancelled".equalsIgnoreCase(o.getStatus())).count();

        Map<String, Object> report = Map.of(
                "deliveredOrders", delivered,
                "cancelledOrders", cancelled,
                "pendingOrders", pending,
                "totalOrders", orders.size()
        );

        return ResponseEntity.ok(report);
    }

    // ✅ 11. Top Categories by Revenue
    @GetMapping("/analytics/top-categories")
    public ResponseEntity<?> getTopCategories() {
        List<ProductOrder> orders = orderService.getAllOrders().stream()
                .filter(o -> "Delivered".equalsIgnoreCase(o.getStatus()) && o.getProduct() != null)
                .collect(Collectors.toList());

        Map<String, Double> categoryRevenue = new HashMap<>();

        for (ProductOrder order : orders) {
            Product p = order.getProduct();
            if (p != null) {
                categoryRevenue.merge(p.getCategory(), order.getPrice() * order.getQuantity(), Double::sum);
            }
        }

        List<Map.Entry<String, Double>> top = categoryRevenue.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toList());

        return ResponseEntity.ok(top);
    }

    // ✅ 12. Export Summary
    @GetMapping("/export/summary")
    public ResponseEntity<?> exportFullSummary() {
        Map<String, Object> full = new LinkedHashMap<>();
        full.put("dashboard", getDashboardSummary().getBody());
        full.put("categorySummary", getCategorySummary().getBody());
        full.put("salesReport", getSalesReport().getBody());
        full.put("monthlyRevenue", getMonthlyRevenue().getBody());
        return ResponseEntity.ok(full);
    }
}
