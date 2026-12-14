package com.hospital.appointment.service;

import com.hospital.appointment.dto.LoginRequest;
import com.hospital.appointment.dto.LoginResponse;
import com.hospital.appointment.entity.BlacklistedToken;
import com.hospital.appointment.entity.User;
import com.hospital.appointment.exception.ResourceNotFoundException;
import com.hospital.appointment.repository.BlacklistedTokenRepository;
import com.hospital.appointment.repository.UserRepository;
import com.hospital.appointment.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final BlacklistedTokenRepository blacklistedTokenRepository;

    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        return new LoginResponse(token, "Bearer", user.getRole().name());
    }

    public void logout(String token) {
        if (!blacklistedTokenRepository.existsByToken(token)) {
            blacklistedTokenRepository.save(BlacklistedToken.builder()
                    .token(token)
                    .expiresAt(jwtUtil.getExpiration(token).toInstant())
                    .build());
        }
    }
}