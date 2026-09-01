package com.example.demo.config;

import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedUsers(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            // ADMIN USER
            if (!userRepository.existsByUsername("admin")) {

                User admin = new User();

                admin.setUsername("admin");
                admin.setEmail("admin@example.com");

                admin.setPassword(
                        passwordEncoder.encode("Admin@123")
                );

                admin.setRole(Role.ADMIN);

                userRepository.save(admin);
            }

            // NORMAL USER
            if (!userRepository.existsByUsername("user")) {

                User user = new User();

                user.setUsername("user");
                user.setEmail("user@example.com");

                user.setPassword(
                        passwordEncoder.encode("User@123")
                );

                user.setRole(Role.USER);

                userRepository.save(user);
            }

            // SECOND USER - FOR OWNERSHIP/SECURITY TESTING
            if (!userRepository.existsByUsername("user2")) {

                User user2 = new User();

                user2.setUsername("user2");
                user2.setEmail("user2@example.com");

                user2.setPassword(
                        passwordEncoder.encode("User2@123")
                );

                user2.setRole(Role.USER);

                userRepository.save(user2);
            }
        };
    }
}