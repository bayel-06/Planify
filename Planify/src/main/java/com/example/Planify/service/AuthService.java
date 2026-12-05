package com.example.Planify.service;

import com.example.Planify.dto.RegisterRequest;
import com.example.Planify.model.UserModel;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserModel register(RegisterRequest request) {
        String password = request.getPassword();
        String confirmPassword = request.getConfirmPassword();

        if (password == null || confirmPassword == null || !password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Пароли не совпадают");
        }

        if (userService.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }

        String passwordHash = passwordEncoder.encode(password);

        return userService.createLocalUser(
                request.getFirstName(),
                request.getLastName(),
                request.getAge(),
                request.getEmail(),
                request.getPhone(),
                passwordHash
        );
    }
}