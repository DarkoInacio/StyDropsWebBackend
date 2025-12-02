package com.stydrops.backend.service;

import com.stydrops.backend.dto.ForgotPasswordRequest;
import com.stydrops.backend.dto.ForgotPasswordResponse;
import com.stydrops.backend.dto.LoginRequest;
import com.stydrops.backend.dto.LoginResponse;
import com.stydrops.backend.dto.ResetPasswordRequest;
import com.stydrops.backend.dto.UserRequest;
import com.stydrops.backend.dto.UserResponse;

import java.util.List;

public interface UserService {
    
    List<UserResponse> getAllUsers();
    
    UserResponse getUserById(Long id);
    
    List<UserResponse> searchUsers(String query);
    
    UserResponse createUser(UserRequest userRequest);
    
    UserResponse updateUser(Long id, UserRequest userRequest);
    
    void deleteUser(Long id);
    
    LoginResponse login(LoginRequest loginRequest);
    
    ForgotPasswordResponse forgotPassword(ForgotPasswordRequest request);
    
    void resetPassword(ResetPasswordRequest request);
}

