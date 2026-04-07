package com.example.shipment.shipment.service;
import com.example.shipment.shipment.dto.UserDto;
import com.example.shipment.shipment.entity.Role;
import com.example.shipment.shipment.entity.User;
import com.example.shipment.shipment.exception.DuplicateResourceException;
import com.example.shipment.shipment.exception.ResourceNotFoundException;
import com.example.shipment.shipment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor

public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserDto.UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        return mapToUserResponse(user);
    }

    public List<UserDto.UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToUserResponse)
                .toList();
    }


    public UserDto.UserResponse createUser(UserDto.CreateUserRequest request){
           // Check if username already exists
           if (userRepository.findByUsername(request.getUsername()).isPresent()) {
               throw new DuplicateResourceException("Username already exists: " + request.getUsername());
           }

           User user = User.builder()
                   .username(request.getUsername())
                   .password(passwordEncoder.encode(request.getPassword()))
                   .Email(request.getEmail())
                   .city(request.getCity())
                   .address(request.getAddress())
                   .phoneNumber(request.getPhoneNumber())
                   .zipCode(request.getZipCode())
                   .role(Role.valueOf(request.getRole()))
                   .build();

           userRepository.save(user);
            return mapToUserResponse(user);
    }


    public UserDto.UserResponse updateUser(Long id, UserDto.CreateUserRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setCity(request.getCity());
        user.setAddress(request.getAddress());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setZipCode(request.getZipCode());
        user.setRole(Role.valueOf(request.getRole()));

        userRepository.save(user);

        return mapToUserResponse(user);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    public UserDto.UserResponse mapToUserResponse(User user){
           return UserDto.UserResponse.builder()
                   .username(user.getUsername())
                   .password(user.getPassword())
                   .email(user.getEmail())
                   .city(user.getCity())
                   .address(user.getAddress())
                   .phoneNumber(user.getPhoneNumber())
                   .zipCode(user.getZipCode())
                   .role(user.getRole().name())
                   .build();
    }





}
