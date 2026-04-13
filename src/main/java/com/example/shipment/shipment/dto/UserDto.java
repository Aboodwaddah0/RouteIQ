package com.example.shipment.shipment.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

public class UserDto {
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Getter
    @Setter
    public static class CreateUserRequest {
        @NotBlank(message = "Username cannot be blank")
        private String username;
        @NotBlank(message = "Password cannot be blank")
        private String password;
        @Email(message = "Invalid email format")
        private String email;
       @NotBlank(message = "Role cannot be blank")
        private String role;
        @Pattern(regexp = "\\d{10,15}", message = "Invalid phone number")
        private String phoneNumber;
        @NotBlank(message = "Address cannot be blank")
        private String address;
        @NotBlank(message = "City cannot be blank")
        private String city;
    }
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Getter
    @Setter
    public static class UserResponse {
        private Long id;
        private String username;
        private String role;
        private String email;
        private String phoneNumber;
        private String address;
        private String city;
    }
}
