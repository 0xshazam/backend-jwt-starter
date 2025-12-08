package com.example.backend.service;

import com.example.backend.dto.RegisterRequest;
import com.example.backend.entity.User;

public interface UserService {
    void registerUser(RegisterRequest request);
    User getUserByEmail(String email);
}
