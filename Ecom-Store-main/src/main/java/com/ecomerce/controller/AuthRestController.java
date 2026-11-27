package com.ecomerce.controller;

import com.ecomerce.dto.*;
import com.ecomerce.model.UserDtls;
import com.ecomerce.security.JwtUtil;
import com.ecomerce.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserService userService;
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequestDTO req) {
        UserDtls u = new UserDtls();
        u.setName(req.getName());
        u.setEmail(req.getEmail());
        u.setMobileNumber(req.getMobileNumber());
        u.setPassword(req.getPassword());
        u.setAddress(req.getAddress());
        u.setCity(req.getCity());
        u.setState(req.getState());
        u.setPincode(req.getPincode());

        UserDtls saved = userService.registerUser(u);

        return ResponseEntity.ok(
                UserResponseDTO.builder()
                        .id(saved.getId())
                        .name(saved.getName())
                        .email(saved.getEmail())
                        .role(saved.getRole())
                        .build()
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO req) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
        );
        UserDetails principal = (UserDetails) auth.getPrincipal();
        String token = jwtUtil.generateToken(principal);

        UserDtls u = userService.getUserByEmail(principal.getUsername());
        return ResponseEntity.ok(
                AuthResponseDTO.builder()
                        .token(token)
                        .user(UserResponseDTO.builder()
                                .id(u.getId())
                                .name(u.getName())
                                .email(u.getEmail())
                                .role(u.getRole())
                                .build())
                        .build()
        );
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }
        UserDtls u = userService.getUserByEmail(userDetails.getUsername());
        return ResponseEntity.ok(
                UserResponseDTO.builder()
                        .id(u.getId())
                        .name(u.getName())
                        .email(u.getEmail())
                        .role(u.getRole())
                        .build()
        );
    }
}
