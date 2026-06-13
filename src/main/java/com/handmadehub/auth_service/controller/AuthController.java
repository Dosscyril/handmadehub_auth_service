package com.handmadehub.auth_service.controller;
import com.handmadehub.auth_service.dto.*;
import com.handmadehub.auth_service.entity.User;
import com.handmadehub.auth_service.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor

public class AuthController {
    private final AuthService authservice;
    @PostMapping("/register")
    public ResponseEntity<AuthResponse>register(@Valid @RequestBody RegisterRequest req){
        return ResponseEntity.status(201).body(authservice.register(req));

    }
    @PostMapping("/login")
    public ResponseEntity<AuthResponse>login (@Valid @RequestBody LoginRequest req){
        return ResponseEntity.ok(authservice.login(req));
    }
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse>refresh(@Valid @RequestBody RefreshTokenRequest req){
        return ResponseEntity.ok(authservice.refreshAccessToken(req));

    }
    @PostMapping("/logout")
    public ResponseEntity<?>logout (@AuthenticationPrincipal User user){
        authservice.logout(user);
        return ResponseEntity.ok().body(new java.util.HashMap<>(){{
            put("success",true);
            put("message","logout Sucessful");
        }});
    }
    @GetMapping("/me")
    public ResponseEntity<AuthResponse>getMe(@AuthenticationPrincipal User user){
        return ResponseEntity.ok(authservice.getMe(user));
    }
}
