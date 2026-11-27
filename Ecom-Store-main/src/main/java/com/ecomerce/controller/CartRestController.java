package com.ecomerce.controller;

import com.ecomerce.model.Cart;
import com.ecomerce.model.UserDtls;
import com.ecomerce.repository.UserRepository;
import com.ecomerce.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartRestController {

    @Autowired
    private CartService cartService;

    @Autowired
    private UserRepository userRepository;

    // ✅ Get cart items of current user
    @GetMapping
    public ResponseEntity<List<Cart>> getCartItems(Authentication authentication) {
        UserDtls user = userRepository.findByEmail(authentication.getName());
        List<Cart> carts = cartService.getCartsByUser(user.getId());
        return ResponseEntity.ok(carts);
    }

    // ✅ Add product to cart for current user
    @PostMapping("/add/{productId}")
    public ResponseEntity<String> addToCart(@PathVariable Integer productId,
                                            Authentication authentication) {
        UserDtls user = userRepository.findByEmail(authentication.getName());
        cartService.saveCart(productId, user.getId());
        return ResponseEntity.ok("Product added to cart successfully.");
    }

    // ✅ Update item quantity (increase or decrease)
    @PutMapping("/update/{cartId}")
    public ResponseEntity<String> updateCartQuantity(@PathVariable Integer cartId,
                                                     @RequestParam String action) {
        cartService.updateQuantity(action, cartId);
        return ResponseEntity.ok("Cart updated successfully.");
    }

    // ✅ Remove item from cart
    @DeleteMapping("/delete/{cartId}")
    public ResponseEntity<String> deleteCartItem(@PathVariable Integer cartId) {
        cartService.updateQuantity("de", cartId);
        return ResponseEntity.ok("Item removed from cart.");
    }
}
