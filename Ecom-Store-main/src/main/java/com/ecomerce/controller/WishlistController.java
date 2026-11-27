package com.ecomerce.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ecomerce.model.UserDtls;
import com.ecomerce.service.UserService;
import com.ecomerce.service.WishlistService;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class WishlistController {

    @Autowired private WishlistService wishlistService;
    @Autowired private UserService userService;

    // Toggle from anywhere, then go back to where user came from
    @GetMapping("/user/wishlist/toggle")
    public String toggle(@RequestParam("pid") Integer productId,
                         Principal principal,RedirectAttributes ra,
                         HttpServletRequest request) {
        if (principal == null) return "redirect:/signin";
        UserDtls user = userService.getUserByEmail(principal.getName());
        wishlistService.toggle(user.getId(), productId);

        String referer = request.getHeader("Referer");
        ra.addFlashAttribute("wishlistaddedSUCCESS", "Wishlist updated successfully.");
        return (referer != null) ? "redirect:" + referer : "redirect:/";
    }
}
