package com.ecomerce.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecomerce.dto.ProductRequestDTO;
import com.ecomerce.dto.ProductResponseDTO;
import com.ecomerce.model.Product;
import com.ecomerce.service.ProductService;

@RestController
@RequestMapping("/api/products")
public class ProductRestController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public ResponseEntity<?> getAllProducts() {
        List<Product> products = productService.getAllActiveProducts();
        List<ProductResponseDTO> response = products.stream()
                .map(ProductResponseDTO::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@PathVariable int id) {
        Product product = productService.getProductById(id);
        if (product == null || !Boolean.TRUE.equals(product.getActive())) {
            return ResponseEntity.status(404).body("Product not found or is inactive");
        }
        return ResponseEntity.ok(ProductResponseDTO.fromEntity(product));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<?> createProduct(@RequestBody ProductRequestDTO req) {
        Product product = req.toEntity();
        product.setActive(true);
        product.setDiscountPrice(product.getPrice() - (product.getPrice() * product.getDiscount() / 100));
        Product saved = productService.saveProduct(product);
        return ResponseEntity.status(201).body(ProductResponseDTO.fromEntity(saved));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable int id, @RequestBody ProductRequestDTO req) {
        Product existing = productService.getProductById(id);
        if (existing == null) {
            return ResponseEntity.status(404).body("Product not found");
        }
        existing.setTitle(req.getTitle());
        existing.setDescription(req.getDescription());
        existing.setCategory(req.getCategory());
        existing.setPrice(req.getPrice());
        existing.setStock(req.getStock());
        existing.setDiscount(req.getDiscount());
        existing.setDiscountPrice(req.getPrice() - (req.getPrice() * req.getDiscount() / 100));
        Product updated = productService.saveProduct(existing);
        return ResponseEntity.ok(ProductResponseDTO.fromEntity(updated));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable int id) {
        boolean deleted = productService.deleteProductById(id);
        if (!deleted) {
            return ResponseEntity.status(404).body("Product not found");
        }
        return ResponseEntity.ok("Product deleted successfully");
    }
}
