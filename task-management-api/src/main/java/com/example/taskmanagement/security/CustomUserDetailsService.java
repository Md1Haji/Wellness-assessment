package com.example.taskmanagement.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    
    // In-memory user storage (for demo purposes)
    // In production, this should be replaced with a database
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Demo user: username=admin, password=admin123
        if ("admin".equals(username)) {
            return new User("admin", 
                    passwordEncoder.encode("admin123"), 
                    new ArrayList<>());
        }
        // Demo user: username=user, password=user123
        if ("user".equals(username)) {
            return new User("user", 
                    passwordEncoder.encode("user123"), 
                    new ArrayList<>());
        }
        throw new UsernameNotFoundException("User not found: " + username);
    }
}
