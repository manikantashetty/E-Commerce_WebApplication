package com.ecomerce.service;

import java.util.List;

import com.ecomerce.model.Wishlist;

public interface WishlistService {
    boolean toggle(Integer userId, Integer productId); // true = added, false = removed
    boolean isWishlisted(Integer userId, Integer productId);
    List<Wishlist> listByUser(Integer userId);
}
