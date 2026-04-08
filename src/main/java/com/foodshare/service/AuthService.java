package com.foodshare.service;

import com.foodshare.dto.AuthRequest;
import com.foodshare.dto.RegisterRequest;
import com.foodshare.dto.AuthResponse;
import com.foodshare.dto.UserDTO;
import com.foodshare.entity.User;
import com.foodshare.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    public AuthResponse register(RegisterRequest request) {
        // Validate
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
        if (existingUser.isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }

        // Create user
        User user = new User();
        user.setId("user_" + System.currentTimeMillis());
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(User.Role.valueOf(request.getRole().toUpperCase()));
        user.setStatus(User.Status.ACTIVE);
        user.setJoinedDate(LocalDate.now());

        User savedUser = userRepository.save(user);

        String token = jwtProvider.generateToken(
            savedUser.getId(),
            savedUser.getEmail(),
            savedUser.getRole().name().toLowerCase()
        );

        return AuthResponse.ofRegistration(token, savedUser);
    }

    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (user.getStatus() == User.Status.BLOCKED) {
            throw new IllegalArgumentException("Your account has been blocked");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        String token = jwtProvider.generateToken(
            user.getId(),
            user.getEmail(),
            user.getRole().name().toLowerCase()
        );

        return AuthResponse.ofSuccess(token, user);
    }

    public UserDTO verifyToken(String token) {
        if (!jwtProvider.validateToken(token)) {
            throw new IllegalArgumentException("Invalid token");
        }

        String userId = jwtProvider.getUserIdFromToken(token);
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.getStatus() == User.Status.BLOCKED) {
            throw new IllegalArgumentException("Your account has been blocked");
        }

        return UserDTO.fromEntity(user);
    }
}
