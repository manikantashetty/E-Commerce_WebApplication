package com.ecomerce.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.ecomerce.model.UserDtls;
import com.ecomerce.repository.UserRepository;

@Service
public class UserDetailsServiceIMPL implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserDtls user = userRepository.findByEmail(username);
        System.out.println(">>> Trying to load user by email: " + username);

        if (user == null) {
            throw new UsernameNotFoundException("User not found with email: " + username);
            
        }

        return new CustomUser(user);
    }
}

































