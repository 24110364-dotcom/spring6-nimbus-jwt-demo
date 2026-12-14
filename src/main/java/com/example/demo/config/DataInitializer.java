package com.example.demo.config;

import com.example.demo.entity.UserEntity;
import com.example.demo.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("student").isEmpty()) {
                userRepository.save(new UserEntity(
                        "student",
                        passwordEncoder.encode("123456"),
                        "ROLE_USER"
                ));
            }
            if (userRepository.findByUsername("admin").isEmpty()) {
                userRepository.save(new UserEntity(
                        "admin",
                        passwordEncoder.encode("admin123"),
                        "ROLE_ADMIN"
                ));
            }
        };
    }
}