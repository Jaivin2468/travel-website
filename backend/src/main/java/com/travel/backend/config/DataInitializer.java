package com.travel.backend.config;

import com.travel.backend.entity.Role;
import com.travel.backend.entity.User;
import com.travel.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@travel.com")) {
            User admin = new User();
            admin.setFullName("Admin");
            admin.setEmail("admin@travel.com");
            admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
            admin.setRole(Role.ADMIN);
            admin.setHomeCity("Vadodara");
            userRepository.save(admin);
        }
    }
}