package com.example.shop.config;

import com.example.shop.entity.User;
import com.example.shop.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner createAccounts(UserRepository repo, PasswordEncoder encoder,
                                     @Value("${app.admin.password}") String adminPassword,
                                     @Value("${app.manager.password}") String managerPassword) {
        return args -> {
            create(repo, encoder, "admin", adminPassword, "ADMIN");
            create(repo, encoder, "manager", managerPassword, "MANAGER");
        };
    }

    private void create(UserRepository repo, PasswordEncoder encoder, String name, String password, String role) {
        if (repo.findByUsername(name).isEmpty()) {
            repo.save(new User(null, name, name + "@shop.local", encoder.encode(password), role));
        }
    }
}
