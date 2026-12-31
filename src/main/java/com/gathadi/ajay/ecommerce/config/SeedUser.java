package com.gathadi.ajay.ecommerce.config;

import com.gathadi.ajay.ecommerce.model.User;
import com.gathadi.ajay.ecommerce.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class SeedUser implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public SeedUser(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // The guard which checks and what happens when a condition is true
        if (userRepository.existsByUsername("ajay")) {
            log.info("User already exists");
            return;
        }

        // Building the user
        User newUser = new User("ajay", "ajay@email.com", passwordEncoder.encode("password"));
        

        // Persisting the user
        userRepository.save(newUser);
        log.info("User saved successfully");
    }
}
