package com.quizmindai.service;

import com.quizmindai.dto.AuthResponse;
import com.quizmindai.dto.LoginRequest;
import com.quizmindai.dto.RegisterRequest;
import com.quizmindai.dto.UserDto;
import com.quizmindai.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    
    UserDto registerUser(RegisterRequest registerRequest);
    
    AuthResponse login(LoginRequest loginRequest);
    
    Optional<UserDto> getUserById(Long id);
    
    Optional<UserDto> getUserByEmail(String email);
    
    List<UserDto> getAllUsers();
    
    UserDto updateUser(Long id, UserDto userDto);
    
    void deleteUser(Long id);
    
    UserDto addRoleToUser(Long userId, String roleName);
    
    UserDto removeRoleFromUser(Long userId, String roleName);
    
    boolean existsByEmail(String email);
    
    User getCurrentUser();
}
