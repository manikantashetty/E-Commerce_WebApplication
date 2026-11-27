package com.ecomerce.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.ecomerce.model.UserDtls;
import com.ecomerce.repository.UserRepository;
import com.ecomerce.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private UserService userService;
	
	@Override
	public void onAuthenticationSuccess(HttpServletRequest request,
	                                    HttpServletResponse response,
	                                    Authentication authentication)
	        throws IOException, ServletException {

	    String username = authentication.getName();
	    UserDtls user = userRepository.findByEmail(username);

	    // ✅ Reset failed attempts on successful login
	    if (user != null && user.getFailedAttempt() > 0) {
	        user.setFailedAttempt(0);
	        user.setAccountNonLocked(true);
	        userRepository.save(user);
	        System.out.println("✅ Reset failed attempts for: " + user.getEmail());
	    }

	    for (GrantedAuthority authority : authentication.getAuthorities()) {
	        String role = authority.getAuthority();

	        if (role.equals("ROLE_ADMIN")) {
	            response.sendRedirect("/admin/index?loginSuccess=true&user=" + username);
	            return;
	        } else if (role.equals("ROLE_USER")) {
	            response.sendRedirect("/user/home?loginSuccess=true&user=" + username);
	            return;
	        }
	    }

	    response.sendRedirect("/?loginSuccess=true&user=" + username);
	}
}
