package com.ecomerce.dto;

import com.ecomerce.model.Product;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductResponseDTO {
    private int id;
    private String title;
    private String description;
    private String category;
    private Double price;
    private int stock;
    private Double discountPrice;
    private String image;

    public static ProductResponseDTO fromEntity(Product p) {
        return ProductResponseDTO.builder()
                .id(p.getId())
                .title(p.getTitle())
                .description(p.getDescription())
                .category(p.getCategory())
                .price(p.getPrice())
                .stock(p.getStock())
                .discountPrice(p.getDiscountPrice())
                .image(p.getImage())
                .build();
    }
}
