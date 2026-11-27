package com.ecomerce.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecomerce.dto.OrderRequestDTO;
import com.ecomerce.dto.OrderResponseDTO;
import com.ecomerce.model.ProductOrder;
import com.ecomerce.model.UserDtls;
import com.ecomerce.repository.UserRepository;
import com.ecomerce.service.OrderService;
import com.ecomerce.util.CommonUtils;

@RestController
@RequestMapping("/api/orders")
public class OrderRestController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CommonUtils commonUtils;
    // ✅ Create order from cart
    @PostMapping("/create")
    public ResponseEntity<?> createOrder(@RequestBody OrderRequestDTO requestDTO,
                                         Authentication authentication) throws Exception {
        UserDtls user = userRepository.findByEmail(authentication.getName());
        orderService.saveOrder(user.getId(), requestDTO.toEntity());
        return ResponseEntity.ok("Order placed successfully.");
    }

    // ✅ Get current user's orders
    @GetMapping("/user")
    public ResponseEntity<?> getUserOrders(Authentication authentication) {
        UserDtls user = userRepository.findByEmail(authentication.getName());
        List<ProductOrder> orders = orderService.getOrdersByUser(user.getId());
        List<OrderResponseDTO> response = orders.stream()
                .map(OrderResponseDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    // ✅ Get specific order details
    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrderById(@PathVariable String orderId,
                                          Authentication authentication) {
        ProductOrder order = orderService.getOrdersByOrderId(orderId);
        if (order == null) {
            return ResponseEntity.status(404).body("Order not found");
        }
        return ResponseEntity.ok(OrderResponseDTO.fromEntity(order));
    }

    // 🛑 Admin only: Get all orders
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<?> getAllOrders() {
        List<ProductOrder> orders = orderService.getAllOrders();
        List<OrderResponseDTO> response = orders.stream()
                .map(OrderResponseDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

 // 🛠 Admin Only: Update order status by Order ID (UUID)
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{orderId}/status")
    public ResponseEntity<?> updateOrderStatusByOrderId(@PathVariable String orderId,
                                                        @RequestParam String value) {
        try {
            // ✅ Find order by UUID
            ProductOrder order = orderService.getOrdersByOrderId(orderId);
            if (order == null) {
                return ResponseEntity.status(404).body("❌ Order not found with ID: " + orderId);
            }

            // ✅ Update order status using its numeric DB ID
            ProductOrder updated = orderService.updateOrderStatus(order.getId(), value);
            if (updated == null) {
                return ResponseEntity.status(400).body("⚠️ Invalid status value or failed to update");
            }

            // ✅ Send email to user
            try {
                commonUtils.sendMailForProductOrder(updated, value);
            } catch (Exception e) {
                e.printStackTrace();
                return ResponseEntity.ok("✅ Order updated but ⚠️ mail sending failed: " + e.getMessage());
            }

            // ✅ Success Response
            return ResponseEntity.ok("✅ Order " + orderId + " updated to " + value + " and mail sent!");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("❌ Internal server error: " + e.getMessage());
        }
    }

}
