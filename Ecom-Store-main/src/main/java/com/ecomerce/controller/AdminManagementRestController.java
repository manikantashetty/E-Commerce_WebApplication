package com.ecomerce.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecomerce.model.UserDtls;
import com.ecomerce.repository.UserRepository;
import com.ecomerce.util.CommonUtils;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminManagementRestController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CommonUtils commonUtils;

    @Value("${app.super.key}")
    private String superKey;

    // ✅ 1. Create a new Admin (requires super key)
    @PostMapping("/saveAdmin")
    public ResponseEntity<?> saveAdmin(@RequestBody AdminCreateRequest req) {
        try {
            if (!req.getSuperKey().equals(superKey)) {
                return ResponseEntity.status(403).body("❌ Invalid Super Passkey!");
            }

            if (userRepository.findByEmail(req.getEmail()) != null) {
                return ResponseEntity.badRequest().body("⚠️ Email already exists!");
            }

            UserDtls admin = new UserDtls();
            admin.setName(req.getName());
            admin.setEmail(req.getEmail());
            admin.setPassword(passwordEncoder.encode(req.getPassword()));
            admin.setMobileNumber(req.getMobileNumber());
            admin.setAddress(req.getAddress());
            admin.setRole("ROLE_ADMIN");
            admin.setEnabled(true);
            admin.setAccountNonLocked(true);
            userRepository.save(admin);

            // ✉️ Send welcome email
            String html = """
                    <h2 style='color:#2874f0;'>🎉 Welcome, %s!</h2>
                    <p>Your <b>Admin Account</b> has been successfully created.</p>
                    <p><b>Email:</b> %s</p>
                    <p>You can now log in and manage the Shopping Cart platform.</p>
                    <hr>
                    <small>© 2025 Shopping Cart | Admin Portal</small>
                    """.formatted(req.getName(), req.getEmail());

            commonUtils.sendHtmlMail(req.getEmail(), "🛍️ Admin Account Created", html);

            return ResponseEntity.ok("✅ Admin created successfully and email sent!");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("❌ Failed to create admin: " + e.getMessage());
        }
    }

    @PutMapping("/toggleAdmin/{id}")
    public ResponseEntity<?> toggleAdmin(
            @PathVariable Integer id,
            @RequestBody AdminToggleRequest req,
            Authentication authentication) {
        try {
            // 🧠 Verify super key
            if (!req.getSuperKey().equals(superKey)) {
                return ResponseEntity.status(403).body("❌ Invalid Super Passkey!");
            }

            // 🧩 Current logged-in admin
            String currentEmail = authentication.getName();
            UserDtls currentAdmin = userRepository.findByEmail(currentEmail);

            // 🛑 Prevent self-deactivation
            if (currentAdmin.getId().equals(id)) {
                return ResponseEntity.status(403).body("⚠️ You cannot deactivate your own account!");
            }

            // 🧩 Find target admin
            Optional<UserDtls> opt = userRepository.findById(id);
            if (opt.isEmpty()) {
                return ResponseEntity.status(404).body("⚠️ Admin not found!");
            }

            UserDtls admin = opt.get();
            admin.setEnabled(req.isEnabled());
            userRepository.save(admin);

            // ✉️ Send notification email
            String html = """
                    <h3>Hello %s,</h3>
                    <p>Your admin account has been <b style='color:%s;'>%s</b> by the Super Admin.</p>
                    <p>You will be notified for any further changes.</p>
                    <hr>
                    <small>© 2025 Shopping Cart</small>
                    """.formatted(
                    admin.getName(),
                    req.isEnabled() ? "green" : "red",
                    req.isEnabled() ? "Activated ✅" : "Deactivated ❌"
            );

            commonUtils.sendHtmlMail(admin.getEmail(), "⚙️ Admin Account Status Changed", html);

            return ResponseEntity.ok("✅ Admin status updated and email sent!");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("❌ Failed to toggle admin: " + e.getMessage());
        }
    }


    // ✅ 3. Delete Admin (requires super key)
    @DeleteMapping("/deleteAdmin/{id}")
    public ResponseEntity<?> deleteAdmin(@PathVariable Integer id, @RequestParam String superKey) {
        try {
            if (!this.superKey.equals(superKey)) {
                return ResponseEntity.status(403).body("❌ Invalid Super Passkey!");
            }

            Optional<UserDtls> opt = userRepository.findById(id);
            if (opt.isEmpty()) {
                return ResponseEntity.status(404).body("⚠️ Admin not found!");
            }

            UserDtls admin = opt.get();
            if ("admin@gmail.com".equalsIgnoreCase(admin.getEmail())) {
                return ResponseEntity.badRequest().body("🚫 Cannot delete the main admin account!");
            }

            userRepository.deleteById(id);

            // ✉️ Send account removal email
            String html = """
                    <h3>Dear %s,</h3>
                    <p>Your admin privileges have been <b>revoked</b> by the Super Admin.</p>
                    <p>If this was unexpected, please contact support.</p>
                    <hr>
                    <small>© 2025 Shopping Cart</small>
                    """.formatted(admin.getName());

            commonUtils.sendHtmlMail(admin.getEmail(), "❌ Admin Account Removed", html);

            return ResponseEntity.ok("✅ Admin deleted successfully and email sent!");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("❌ Failed to delete admin: " + e.getMessage());
        }
    }

    // ✅ 4. Get All Admins (for listing in dashboard)
    @GetMapping("/getAllAdmins")
    public ResponseEntity<List<UserDtls>> getAllAdmins() {
        List<UserDtls> admins = userRepository.findByRole("ROLE_ADMIN");
        return ResponseEntity.ok(admins);
    }

    // 🧾 Inner DTO Classes
    public static class AdminCreateRequest {
        private String name;
        private String email;
        private String password;
        private String mobileNumber;
        private String address;
        private String superKey;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getMobileNumber() { return mobileNumber; }
        public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        public String getSuperKey() { return superKey; }
        public void setSuperKey(String superKey) { this.superKey = superKey; }
    }

    public static class AdminToggleRequest {
        private boolean enabled;
        private String superKey;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getSuperKey() { return superKey; }
        public void setSuperKey(String superKey) { this.superKey = superKey; }
    }
}
