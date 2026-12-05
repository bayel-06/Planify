package com.example.Planify.service;

import com.example.Planify.model.UserModel;
import com.example.Planify.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<UserModel> findByEmail(String email) {
        String normalized = normalizeEmail(email);
        if (normalized == null) {
            return Optional.empty();
        }
        return userRepository.findByEmail(normalized);
    }

    public boolean existsByEmail(String email) {
        String normalized = normalizeEmail(email);
        if (normalized == null) {
            return false;
        }
        return userRepository.existsByEmail(normalized);
    }

    @Transactional
    public UserModel createLocalUser(
            String firstName,
            String lastName,
            Short age,
            String email,
            String phone,
            String passwordHash
    ) {
        String normalizedEmail = normalizeEmail(email);
        if (normalizedEmail == null || userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }

        UserModel user = new UserModel();
        user.setFirstName(firstName.trim());
        user.setLastName(lastName.trim());
        user.setAge(age);
        user.setEmail(normalizedEmail);
        user.setPhone(phone != null ? phone.trim() : null);
        user.setPasswordHash(passwordHash);
        user.setAuthProvider("LOCAL");
        user.setCreatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    @Transactional
    public UserModel findOrCreateGoogleUser(
            String email,
            String firstName,
            String lastName,
            String googleId
    ) {
        String normalizedEmail = normalizeEmail(email);
        Optional<UserModel> existing = findByEmail(normalizedEmail);

        if (existing.isPresent()) {
            UserModel user = existing.get();
            if (user.getGoogleId() == null && googleId != null) {
                user.setGoogleId(googleId);
            }
            if ((user.getFirstName() == null || user.getFirstName().isBlank()) && firstName != null) {
                user.setFirstName(firstName.trim());
            }
            if ((user.getLastName() == null || user.getLastName().isBlank()) && lastName != null) {
                user.setLastName(lastName.trim());
            }
            return userRepository.save(user);
        }

        UserModel newUser = new UserModel();
        newUser.setFirstName(firstName != null && !firstName.isBlank() ? firstName.trim() : "User");
        newUser.setLastName(lastName != null && !lastName.isBlank() ? lastName.trim() : "Google");
        newUser.setEmail(normalizedEmail);
        newUser.setGoogleId(googleId);
        newUser.setAuthProvider("GOOGLE");
        newUser.setCreatedAt(LocalDateTime.now());

        return userRepository.save(newUser);
    }

    @Transactional
    public UserModel updateProfile(
            Long userId,
            String firstName,
            String lastName,
            Short age,
            String phone,
            String city,
            Double latitude,
            Double longitude
    ) {
        UserModel user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        user.setFirstName(firstName.trim());
        user.setLastName(lastName.trim());
        user.setAge(age);
        user.setPhone(phone != null ? phone.trim() : null);
        user.setCity(city != null ? city.trim() : null);
        user.setLatitude(latitude);
        user.setLongitude(longitude);

        return userRepository.save(user);
    }

    private String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }
        String trimmed = email.trim().toLowerCase();
        return trimmed.isEmpty() ? null : trimmed;
    }
}