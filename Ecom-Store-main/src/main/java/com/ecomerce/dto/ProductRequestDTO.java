package com.ecomerce.dto;

import com.ecomerce.model.Product;
import lombok.Data;

@Data
public class ProductRequestDTO {
    private String title;
    private String description;
    private String category;
    private Double price;
    private int stock;
    private int discount;
    private String image; // Optional

    public Product toEntity() {
        Product p = new Product();
        p.setTitle(this.title);
        p.setDescription(this.description);
        p.setCategory(this.category);
        p.setPrice(this.price);
        p.setStock(this.stock);
        p.setDiscount(this.discount);
        p.setImage(this.image != null ? this.image : "default.png");
        return p;
    }
}
