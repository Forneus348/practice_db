package com.example.practice_db.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {

    @Null(message = "ID should not be provided for creation")
    private Long id;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Size(max = 255, message = "Email cannot exceed 255 characters")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    @Size(max = 255, message = "Password cannot exceed 255 characters")
    private String password;

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Pattern(regexp = "^\\+?[0-9\\s\\-()]{7,20}$",
            message = "Phone number must be valid (7-20 digits)")
    @Size(max = 20, message = "Phone cannot exceed 20 characters")
    private String phone;

    @Null(message = "Registration date should not be provided")
    private LocalDateTime registrationDate;

    @AssertTrue(message = "Active status must be true for new users")
    private Boolean isActive;
}