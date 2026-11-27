package com.ecomerce.dto;

import com.ecomerce.model.ProductOrder;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class OrderResponseDTO {
    private String orderId;
    private LocalDate orderDate;
    private String productName;
    private Double price;
    private Integer quantity;
    private String status;
    private String paymentType;

    public static OrderResponseDTO fromEntity(ProductOrder order) {
        return OrderResponseDTO.builder()
                .orderId(order.getOrderId())
                .orderDate(order.getOrderDate())
                .productName(order.getProduct().getTitle())
                .price(order.getPrice())
                .quantity(order.getQuantity())
                .status(order.getStatus())
                .paymentType(order.getPaymentType())
                .build();
    }
}
