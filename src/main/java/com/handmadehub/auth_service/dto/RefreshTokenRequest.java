package com.handmadehub.auth_service.dto;
import jakarta.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
@Data

public class RefreshTokenRequest {
    @NotBlank(message = "refresh token is reqired")
    private String refreshToken;
}
