package com.handmadehub.auth_service.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;
@Data
public class UpdateProfileRequest {
    @Size(min=2,max = 50,message = "name must be between 2 and 50 characters")
    private String name;
    @Email(message = "invalid email format")
    private String email;
}
