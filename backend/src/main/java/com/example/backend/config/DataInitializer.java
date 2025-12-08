package com.example.backend.config;

import com.example.backend.entity.Role;
import com.example.backend.entity.User;
import com.example.backend.repository.RoleRepository;
import com.example.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        //initializing the roles
        for (Role.RoleName roleName : Role.RoleName.values()) {
            if (roleRepository.findRoleByName(roleName).isEmpty()) {
                roleRepository.save(new Role(null, roleName));
            }
        }
        //initializing a super admin
        if (userRepository.findUserByEmail("admin@gmail.com").isEmpty()) {
            // On récupère le rôle qu'on vient de créer
            Role adminRole = roleRepository.findRoleByName(Role.RoleName.ROLE_ADMIN)
                    .orElseThrow(() -> new RuntimeException("Error: Role ADMIN is not found."));

            User admin = new User();
            admin.setEmail("admin@gmail.com");
            admin.setPassword(passwordEncoder.encode("1234"));
            admin.setNom("Admin");
            admin.setPrenom("Principal");
            admin.setTelephone("0606060606");
            admin.setRole(adminRole);

            userRepository.save(admin);

            System.out.println("SUPER ADMIN créé : admin@gmail.com / 1234");
        }
    }
}
