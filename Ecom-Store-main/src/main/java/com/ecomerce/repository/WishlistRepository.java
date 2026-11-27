package com.ecomerce.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecomerce.model.Wishlist;

public interface WishlistRepository extends JpaRepository<Wishlist, Integer> {

    Optional<Wishlist> findByUserIdAndProductId(Integer userId, Integer productId);

    List<Wishlist> findByUserId(Integer userId);

    long countByUserId(Integer userId);
}
