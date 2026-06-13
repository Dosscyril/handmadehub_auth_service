package com.handmadehub.auth_service.dto;
import jakarta.validation.constraints.*;
import lombok.Data;
@Data
public class RegisterRequest {
    @NotBlank(message = "Name is reuoired")
    @Size(min=2,max=50,message = "Name must be between 2 and 50 characters")
    private String name;
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;
    @NotBlank(message = "password is required")
    @Size(min=8,message = "password must be at least 8 characters")
    private String password;
    
}
