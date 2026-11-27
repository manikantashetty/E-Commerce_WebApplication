package com.ecomerce.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.ecomerce.model.Product;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    List<Product> findByActiveTrue();

    List<Product> findByCategory(String category);

//    List<Product> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String title, String category);
    Page<Product> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(
            String title, String category, Pageable pageable);
    // ✅ New method for pagination
    Page<Product> findByActiveTrue(Pageable pageable);
    Page<Product> findByCategoryAndActiveTrue(String category, Pageable pageable);

    @Query(value = """
    	    SELECT p.title
    	    FROM product_order o
    	    JOIN product p ON o.product_id = p.id
    	    GROUP BY p.id, p.title
    	    ORDER BY SUM(o.quantity) DESC
    	    LIMIT 1
    	    """, nativeQuery = true)
    	String findTopSellingProductName();

}
