package com.ecomerce.service;

import java.io.IOException;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.ecomerce.model.UserDtls;

public interface UserService {

	public UserDtls registerUser(UserDtls user);

	public UserDtls getUserByEmail(String email);

	public List<UserDtls> getAllUsers(String role);

	public Boolean updateUserAccountStatus(Boolean status, Integer id);

	public void increaseFailedAttempt(UserDtls user);

	public void userAccountLock(UserDtls user);

	public boolean unlockAccountTimeExpired(UserDtls user);

	public void resetAttempt(int userId);

	public void updateUserResetToken(String email, String resetToken);
	
	public UserDtls getUserByToken(String Token);
	
	public UserDtls updateUser(UserDtls user);

	public UserDtls updateUserProfile(UserDtls user,MultipartFile img) throws IOException;
}
