
package com.docflow.backend.service;

import com.docflow.backend.entity.User;
import com.docflow.backend.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    // User Registration
    public User registerUser(String fullName, String email, String password) {

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered");
        }

        String encryptedPassword = passwordEncoder.encode(password);

        User user = new User(
            fullName,
            email,
            encryptedPassword,
            "USER"
        );

        return userRepository.save(user);
    }

    // User Login
    public boolean loginUser(String email, String password) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                    "Invalid email or password"
                ));

        boolean passwordMatches = passwordEncoder.matches(
            password,
            user.getPassword()
        );

        if (!passwordMatches) {
            throw new IllegalArgumentException(
                "Invalid email or password"
            );
        }

        return true;
    }
}
