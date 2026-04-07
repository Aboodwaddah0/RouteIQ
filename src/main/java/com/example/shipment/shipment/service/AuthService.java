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
public AuthDto.RegisterResponse register(AuthDto.RegisterRequest request) {

    if (userRepository.findByUsername(request.getUsername()).isPresent()) {
        throw new DuplicateResourceException("Username already exists: " + request.getUsername());
    }

    User user=User.builder()
            .username(request.getUsername())
            .password(passwordEncoder.encode(request.getPassword()))
            .Email(request.getEmail())
            .city(request.getCity())
            .address(request.getAddress())
            .phoneNumber(request.getPhoneNumber())
            .role(Role.valueOf(request.getRole()))
            .build();
            userRepository.save(user);

   return AuthDto.RegisterResponse.builder()
           .username(user.getUsername())
           .Email(user.getEmail())
           .password(user.getPassword())
           .city(user.getCity())
           .address(user.getAddress())
           .phoneNumber(user.getPhoneNumber())
           .build();
}


    public AuthDto.LoginResponse login(AuthDto.LoginRequest request) {

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.getUsername()));
        if  (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid password");
        }

        String generatedToken = jwtService.generateToken(new CustomUserDetails(user));

        return AuthDto.LoginResponse.builder()
                .token(generatedToken)
                .message("Login successful")
                .build();
    }



}
