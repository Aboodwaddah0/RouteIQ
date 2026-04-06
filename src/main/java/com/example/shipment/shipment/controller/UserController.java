package com.example.shipment.shipment.controller;

import com.example.shipment.shipment.dto.UserDto;
import com.example.shipment.shipment.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;


    @PostMapping
    public UserDto.UserResponse createUser(@RequestBody UserDto.CreateUserRequest request) {
        return userService.createUser(request);
    }


    @GetMapping
    public List<UserDto.UserResponse> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    public UserDto.UserResponse getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }


    @PutMapping("/{id}")
    public UserDto.UserResponse updateUser(
            @PathVariable Long id,
            @RequestBody UserDto.CreateUserRequest request) {
        return userService.updateUser(id, request);
    }


    @DeleteMapping("/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "User deleted successfully";
    }
}