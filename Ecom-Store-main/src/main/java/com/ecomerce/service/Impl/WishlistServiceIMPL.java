package com.ecomerce.service.Impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecomerce.model.Product;
import com.ecomerce.model.UserDtls;
import com.ecomerce.model.Wishlist;
import com.ecomerce.repository.ProductRepository;
import com.ecomerce.repository.UserRepository;
import com.ecomerce.repository.WishlistRepository;
import com.ecomerce.service.WishlistService;

@Service
public class WishlistServiceIMPL implements WishlistService {

    @Autowired private WishlistRepository wishlistRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private ProductRepository productRepository;

    @Override
    public boolean toggle(Integer userId, Integer productId) {
        var existing = wishlistRepository.findByUserIdAndProductId(userId, productId);
        if (existing.isPresent()) {
            wishlistRepository.delete(existing.get());
            return false; // removed
        }
        UserDtls user = userRepository.findById(userId).orElseThrow();
        Product product = productRepository.findById(productId).orElseThrow();
        Wishlist w = new Wishlist();
        w.setUser(user);
        w.setProduct(product);
        wishlistRepository.save(w);
        return true; // added
    }

    @Override
    public boolean isWishlisted(Integer userId, Integer productId) {
        return wishlistRepository.findByUserIdAndProductId(userId, productId).isPresent();
    }

    @Override
    public List<Wishlist> listByUser(Integer userId) {
        return wishlistRepository.findByUserId(userId);
    }
}
