package com.tim.wallet_system.service.serviceImpl;

import com.tim.wallet_system.dto.request.LoginRequest;
import com.tim.wallet_system.dto.respone.LoginResponse;
import com.tim.wallet_system.entity.User;
import com.tim.wallet_system.exception.AuthenticationException;
import com.tim.wallet_system.repository.UserRepository;
import com.tim.wallet_system.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    public LoginResponse login(LoginRequest request) {
        log.info("Attempting login for user: {}", request.getEmail());
        
        try {
            // Authenticate user
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            
            // Load user details
            UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
            
            // Generate JWT token
            String token = jwtUtil.generateToken(userDetails);
            
            // Get user info
            User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AuthenticationException("User not found"));
            
            log.info("Login successful for user: {}", request.getEmail());
            
            return LoginResponse.builder()
                .token(token)
                .type("Bearer")
                .userId(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .build();
            
        } catch (BadCredentialsException e) {
            log.error("Invalid credentials for user: {}", request.getEmail());
            throw new AuthenticationException("Invalid email or password");
        }
    }
}