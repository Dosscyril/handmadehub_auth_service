package com.handmadehub.auth_service.dto;
import lombok.*;
@Data @Builder @AllArgsConstructor @NoArgsConstructor
public class AuthResponse {
    private boolean success;
    private String message;
    private UserDTO user;
    private String accessToken;
    private String refreshToken;
    @Data @Builder @AllArgsConstructor @NoArgsConstructor
    public static class UserDTO {
    private Long id;
    private String name;
    private String email;
    private String role;
        
    }
}
