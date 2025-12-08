package com.example.backend.mapper;

import com.example.backend.dto.RegisterRequest;
import com.example.backend.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public User toEntity(RegisterRequest request) {
        return User.builder()
                .email(request.getEmail())
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .telephone(request.getTelephone())
                // Le Service se chargera de : user.setRole(roleRepository.findByName(...))
                .build();
    }
}
