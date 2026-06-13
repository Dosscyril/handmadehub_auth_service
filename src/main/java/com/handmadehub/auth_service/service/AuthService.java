package com.handmadehub.auth_service.service;

import com.handmadehub.auth_service.dto.*;
import com.handmadehub.auth_service.entity.User;
import com.handmadehub.auth_service.repository.UserRepository;
import com.handmadehub.auth_service.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    // POST /api/auth/register
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new RuntimeException("User already exists with this email");
        }

        User user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .build();

        // Save first to get real DB generated id
        userRepository.save(user);

        // Now generate tokens with real id
        String at = jwtUtil.generateAccessToken(user.getId(), user.getRole().name());
        String rt = jwtUtil.generateRefreshToken(user.getId());
        user.setRefreshToken(rt);
        userRepository.save(user);

        return buildAuthResponse("User registered successfully", user, at, rt);
    }

    // POST /api/auth/login
    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getRole().name());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());
        user.setRefreshToken(refreshToken);
        userRepository.save(user);

        return buildAuthResponse("Login successful", user, accessToken, refreshToken);
    }

    // POST /api/auth/refresh
    public AuthResponse refreshAccessToken(RefreshTokenRequest req) {
        Long userId = jwtUtil.verifyRefreshToken(req.getRefreshToken());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (!req.getRefreshToken().equals(user.getRefreshToken())) {
            throw new RuntimeException("Invalid refresh token");
        }

        String newAccessToken = jwtUtil.generateAccessToken(user.getId(), user.getRole().name());

        return AuthResponse.builder()
                .success(true)
                .message("Token refreshed successfully")
                .accessToken(newAccessToken)
                .build();
    }

    // POST /api/auth/logout
    public void logout(User user) {
        user.setRefreshToken(null);
        userRepository.save(user);
    }

    // GET /api/auth/me
    public AuthResponse getMe(User user) {
        return AuthResponse.builder()
                .success(true)
                .message("User profile retrieved")
                .user(AuthResponse.UserDTO.builder()
                        .id(user.getId())
                        .name(user.getName())
                        .email(user.getEmail())
                        .role(user.getRole().name())
                        .build())
                .build();
    }

    private AuthResponse buildAuthResponse(String message, User user, String at, String rt) {
        return AuthResponse.builder()
                .success(true)
                .message(message)
                .user(AuthResponse.UserDTO.builder()
                        .id(user.getId())
                        .name(user.getName())
                        .email(user.getEmail())
                        .role(user.getRole().name())
                        .build())
                .accessToken(at)
                .refreshToken(rt)
                .build();
    }
}