package com.ecomerce.service.Impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.ecomerce.model.UserDtls;
import com.ecomerce.repository.UserRepository;
import com.ecomerce.service.UserService;
import com.ecomerce.util.AppConstant;
import com.ecomerce.util.CommonUtils;

import jakarta.annotation.PostConstruct;

@Service
public class UserServiceIMPL implements UserService {

	@Autowired
	private UserRepository userRepository;
	@Autowired
	private PasswordEncoder passwordEncoder;
	@Autowired
	private CommonUtils commonUtils;

	@PostConstruct
	public void testPassword() {
		String raw = "admin123";
		String encoded = "$2a$10$7Pl4Lz9/r7fl4kbAKFjR9egyiJzG1DytgeqTdhzLy/kMt4yrkKHY.";
		System.out.println("Password matches: " + passwordEncoder.matches(raw, encoded));
	}

	@Override
	public UserDtls registerUser(UserDtls user) {
	    user.setRole("ROLE_USER");
	    user.setEnabled(true);
	    user.setAccountNonLocked(true);
	    user.setFailedAttempt(0);
	    user.setPassword(passwordEncoder.encode(user.getPassword()));

	    UserDtls newUser = userRepository.save(user);

	    // ✅ Send welcome email
	    try {
	        String subject = "🎉 Welcome to Shopping Cart!";
	        String message = """
	            Hello %s,<br><br>
	            Welcome to <b>Shopping Cart</b>! 🎊<br>
	            Your account has been created successfully.<br><br>
	            You can now log in anytime using your email <b>%s</b>.<br><br>
	            Explore the latest deals and enjoy shopping! 🛒<br><br>
	            Regards,<br>
	            <b>Shopping Cart Team</b>
	            """.formatted(user.getName(), user.getEmail());

	        commonUtils.sendHtmlMail(user.getEmail(), subject, message);
	        System.out.println("✅ Welcome email sent to: " + user.getEmail());
	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return newUser;
	}


	@Override
	public UserDtls getUserByEmail(String email) {
		return userRepository.findByEmail(email);
	}

	@Override
	public List<UserDtls> getAllUsers(String role) {
		return userRepository.findByRole(role);
	}

	@Override
	public Boolean updateUserAccountStatus(Boolean status, Integer id) {
		Optional<UserDtls> findByUserId = userRepository.findById(id);
		if (findByUserId.isPresent()) {
			UserDtls userDtls = findByUserId.get();
			if (status != null) {
				userDtls.setEnabled(status);
				userRepository.save(userDtls);
				return true;
			}
		}
		return false;
	}

	@Override
	public void increaseFailedAttempt(UserDtls user) {

		int attempt = user.getFailedAttempt() + 1;
		user.setFailedAttempt(attempt);
		userRepository.save(user);
	}

	@Override
	public void userAccountLock(UserDtls user) {

		user.setAccountNonLocked(false);
		user.setLockTime(new Date());
		userRepository.save(user);
	}

	@Override
	public boolean unlockAccountTimeExpired(UserDtls user) {
	    long lockTime = user.getLockTime().getTime();
	    long lockTimeInMillis = lockTime + AppConstant.UNLOCK_DURATION_TIME;
	    long currentTime = System.currentTimeMillis();

	    if (lockTimeInMillis < currentTime) {
	        user.setAccountNonLocked(true);
	        user.setLockTime(null);
	        user.setFailedAttempt(0);
	        userRepository.save(user);

	        // ✅ Send unlock mail
	        try {
	            String subject = "🔓 Account Unlocked - Shopping Cart";
	            String body = """
	                Hello %s,<br><br>
	                Great news! Your account has been automatically unlocked after the lock period.<br>
	                You can now log in again to your Shopping Cart account.<br><br>
	                <b>Tip:</b> Please ensure to enter the correct password next time.<br><br>
	                Regards,<br>Shopping Cart Security Team
	                """.formatted(user.getName());

	            commonUtils.sendHtmlMail(user.getEmail(), subject, body);
	            System.out.println("✅ Unlock email sent to: " + user.getEmail());
	        } catch (Exception e) {
	            e.printStackTrace();
	        }

	        return true;
	    }
	    return false;
	}


	@Override
	public void resetAttempt(int userId) {
		// TODO Auto-generated method stub

	}

	@Override
	public void updateUserResetToken(String email, String resetToken) {

		UserDtls findByEmail = userRepository.findByEmail(email);
		findByEmail.setToken(resetToken);
		userRepository.save(findByEmail);
	}

	@Override
	public UserDtls getUserByToken(String Token) {
		return userRepository.findByToken(Token);
	}

	@Override
	public UserDtls updateUser(UserDtls user) {
		return userRepository.save(user);
	}

	@Override
	public UserDtls updateUserProfile(UserDtls user, MultipartFile img) throws IOException {
	    UserDtls dbUser = userRepository.findById(user.getId())
	            .orElseThrow(() -> new RuntimeException("User not found with ID: " + user.getId()));

	    // ✅ Update basic fields
	    dbUser.setName(user.getName());
	    dbUser.setMobileNumber(user.getMobileNumber());
	    dbUser.setAddress(user.getAddress());
	    dbUser.setCity(user.getCity());
	    dbUser.setState(user.getState());
	    dbUser.setPincode(user.getPincode());

	    // ✅ Update image only if provided
	    if (!img.isEmpty()) {
	        dbUser.setProfileImage(img.getOriginalFilename());

	        // Save file
	        Path profileDir = Paths.get("src/main/resources/static/img/profile_img");
	        Files.createDirectories(profileDir);
	        Files.copy(img.getInputStream(), profileDir.resolve(img.getOriginalFilename()), StandardCopyOption.REPLACE_EXISTING);
	    }

	    // ✅ Save and return updated user
	    return userRepository.save(dbUser);
	}

}
