package com.ecomerce.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import com.ecomerce.model.UserDtls;
import com.ecomerce.repository.UserRepository;
import com.ecomerce.service.UserService;
import com.ecomerce.util.AppConstant;
import com.ecomerce.util.CommonUtils;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class LoginFailHandler extends SimpleUrlAuthenticationFailureHandler {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private CommonUtils commonUtils;
	
	@Autowired
	@Lazy
	private UserService userService;

	@Override
	public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
	                                    AuthenticationException exception)
	        throws IOException, ServletException {

	    String email = request.getParameter("username");
	    UserDtls userDtls = userRepository.findByEmail(email);

	    if (userDtls == null) {
	        exception = new LockedException("Invalid email or password.");
	    } 
	    else if (!userDtls.isEnabled()) {
	        exception = new LockedException("Your account is inactive. Please contact support.");
	    } 
	    else if (Boolean.TRUE.equals(userDtls.getAccountNonLocked())) {
	        if (userDtls.getFailedAttempt() < AppConstant.MAX_FAILED_ATTEMPTS - 1) {
	            userService.increaseFailedAttempt(userDtls);
	            exception = new BadCredentialsException(
	                "Incorrect password. Remaining attempts: " + (AppConstant.MAX_FAILED_ATTEMPTS - userDtls.getFailedAttempt()));
	        } else {
	            userService.userAccountLock(userDtls);

	            // ✅ Send email alert for account lock
	            try {
	                String subject = "⚠️ Account Locked - Shopping Cart";
	                String body = """
	                    Hello %s,
	                    
	                    Your account has been temporarily locked due to 3 incorrect login attempts.
	                    Please wait for 20 seconds before trying again.
	                    
	                    Regards,
	                    Shopping Cart Security Team
	                    """.formatted(userDtls.getName());
	                
	                commonUtils.sendHtmlMail(userDtls.getEmail(), subject, body);
	            } catch (Exception e) {
	                e.printStackTrace();
	            }

	            exception = new LockedException("Your account is locked due to 3 failed attempts. Check your email for details.");
	        }
	    } 
	    else {
	        if (userService.unlockAccountTimeExpired(userDtls)) {
	            exception = new LockedException("Your account is now unlocked, please try again.");
	        } else {
	            exception = new LockedException("Your account is locked. Try again after 20 seconds.");
	        }
	    }

	    super.setDefaultFailureUrl("/signin?error=true");
	    super.onAuthenticationFailure(request, response, exception);
	}



}
