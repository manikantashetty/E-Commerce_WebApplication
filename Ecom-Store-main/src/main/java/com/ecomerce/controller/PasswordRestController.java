package com.ecomerce.controller;

import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.ecomerce.model.UserDtls;
import com.ecomerce.repository.UserRepository;
import com.ecomerce.service.UserService;
import com.ecomerce.util.CommonUtils;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/auth")
public class PasswordRestController {

    @Autowired private UserRepository userRepository;
    @Autowired private UserService userService;
    @Autowired private CommonUtils commonUtils;
    @Autowired private PasswordEncoder passwordEncoder;

    // ✅ 1️⃣ Forgot Password - send email with token
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request, HttpServletRequest httpReq) {
        String email = request.get("email");
        UserDtls user = userRepository.findByEmail(email);

        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", "Email not found!"
            ));
        }

        String token = UUID.randomUUID().toString();
        userService.updateUserResetToken(email, token);

        boolean sent = commonUtils.sendMail(email, token, httpReq);
        if (!sent) {
            return ResponseEntity.internalServerError().body(Map.of(
                "status", "error",
                "message", "Failed to send reset email."
            ));
        }

        return ResponseEntity.ok(Map.of(
            "status", "success",
            "message", "Reset password link sent to your email.",
            "token", token
        ));
    }

    // ✅ 2️⃣ Reset Password - using token
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String token = request.get("token");
        String newPassword = request.get("newPassword");

        UserDtls user = userService.getUserByToken(token);
        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of(
                "status", "error",
                "message", "Invalid or expired token!"
            ));
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setToken(null);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
            "status", "success",
            "message", "Password reset successfully. You can now log in."
        ));
    }
}
