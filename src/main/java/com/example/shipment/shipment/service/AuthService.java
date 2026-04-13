package com.example.shipment.shipment.service;

import com.example.shipment.shipment.dto.AuthDto;
import com.example.shipment.shipment.dto.UserDto;
import com.example.shipment.shipment.entity.Role;
import com.example.shipment.shipment.entity.User;
import com.example.shipment.shipment.exception.DuplicateResourceException;
import com.example.shipment.shipment.exception.InvalidCredentialsException;
import com.example.shipment.shipment.exception.ResourceNotFoundException;
import com.example.shipment.shipment.repository.UserRepository;
import lombok.AllArgsConstructor;
import com.example.shipment.shipment.entity.CustomUserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuthService {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthDto.LoginResponse login(AuthDto.LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.getUsername()));
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid password");
        }

        String generatedToken = jwtService.generateToken(new CustomUserDetails(user));

        return AuthDto.LoginResponse.builder()
                .token(generatedToken)
                .message("Login successful")
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }

    public UserDto.UserResponse register(UserDto.CreateUserRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new DuplicateResourceException("Username already exists: " + request.getUsername());
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .Email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .address(request.getAddress())
                .city(request.getCity())
                .role(Role.valueOf(request.getRole().toUpperCase()))
                .build();

        User savedUser = userRepository.save(user);

        return UserDto.UserResponse.builder()
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .phoneNumber(savedUser.getPhoneNumber())
                .address(savedUser.getAddress())
                .city(savedUser.getCity())
                .role(savedUser.getRole().name())
                .build();
    }
}
