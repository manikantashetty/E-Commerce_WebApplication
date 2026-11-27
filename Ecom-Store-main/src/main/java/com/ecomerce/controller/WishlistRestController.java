package com.ecomerce.controller;

import java.security.Principal;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ecomerce.model.UserDtls;
import com.ecomerce.model.Wishlist;
import com.ecomerce.service.UserService;
import com.ecomerce.service.WishlistService;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistRestController {

    @Autowired private WishlistService wishlistService;
    @Autowired private UserService userService;

    // ✅ 1️⃣ Get all wishlist items for current user
    @GetMapping
    public ResponseEntity<?> getWishlist(Principal principal) {
        if (principal == null)
            return ResponseEntity.status(401).body(Map.of("error", "User not authenticated"));

        UserDtls user = userService.getUserByEmail(principal.getName());
        List<Wishlist> wishlist = wishlistService.listByUser(user.getId());

        // ✅ FIX: Use explicit HashMap for stable typing
        List<Map<String, Object>> result = wishlist.stream().map(w -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", w.getId());
            map.put("productId", w.getProduct().getId());
            map.put("productTitle", w.getProduct().getTitle());
            map.put("productImage", w.getProduct().getImage());
            map.put("productPrice", w.getProduct().getDiscountPrice());
            return map;
        }).toList();

        return ResponseEntity.ok(result);
    }


    // ✅ 2️⃣ Toggle wishlist item
    @PostMapping("/toggle/{productId}")
    public ResponseEntity<?> toggleWishlist(@PathVariable Integer productId, Principal principal) {
        if (principal == null)
            return ResponseEntity.status(401).body(Map.of("error", "User not authenticated"));

        UserDtls user = userService.getUserByEmail(principal.getName());
        boolean added = wishlistService.toggle(user.getId(), productId);

        String message = added ? "Product added to wishlist" : "Product removed from wishlist";
        return ResponseEntity.ok(Map.of(
                "status", added ? "added" : "removed",
                "message", message
        ));
    }

    // ✅ 3️⃣ Remove an item from wishlist
    @DeleteMapping("/{productId}")
    public ResponseEntity<?> removeFromWishlist(@PathVariable Integer productId, Principal principal) {
        if (principal == null)
            return ResponseEntity.status(401).body(Map.of("error", "User not authenticated"));

        UserDtls user = userService.getUserByEmail(principal.getName());
        boolean removed = !wishlistService.toggle(user.getId(), productId);

        return ResponseEntity.ok(Map.of(
                "status", "removed",
                "message", "Item removed from wishlist"
        ));
    }

    // ✅ 4️⃣ Check if a product is wishlisted
    @GetMapping("/check/{productId}")
    public ResponseEntity<?> checkWishlist(@PathVariable Integer productId, Principal principal) {
        if (principal == null)
            return ResponseEntity.ok(Map.of("isWishlisted", false));

        UserDtls user = userService.getUserByEmail(principal.getName());
        boolean isWishlisted = wishlistService.isWishlisted(user.getId(), productId);

        return ResponseEntity.ok(Map.of("isWishlisted", isWishlisted));
    }

    // ✅ 5️⃣ Get wishlist count
    @GetMapping("/count")
    public ResponseEntity<?> countWishlist(Principal principal) {
        if (principal == null)
            return ResponseEntity.ok(Map.of("count", 0));

        UserDtls user = userService.getUserByEmail(principal.getName());
        long count = wishlistService.listByUser(user.getId()).size();

        return ResponseEntity.ok(Map.of("count", count));
    }
}
