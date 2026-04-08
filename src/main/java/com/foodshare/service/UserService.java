package com.foodshare.service;

import com.foodshare.dto.UserDTO;
import com.foodshare.entity.User;
import com.foodshare.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public UserDTO getUserProfile(String userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return UserDTO.fromEntity(user);
    }

    public UserDTO updateUserProfile(String userId, String name, String phone) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setName(name);
        user.setPhone(phone);
        User updated = userRepository.save(user);
        return UserDTO.fromEntity(updated);
    }

    public List<UserDTO> getAllUsers(String role, String status) {
        List<User> users;

        if (role != null && status != null) {
            users = userRepository.findByRoleAndStatus(
                User.Role.valueOf(role.toUpperCase()),
                User.Status.valueOf(status.toUpperCase())
            );
        } else if (role != null) {
            users = userRepository.findByRole(User.Role.valueOf(role.toUpperCase()));
        } else if (status != null) {
            users = userRepository.findByStatus(User.Status.valueOf(status.toUpperCase()));
        } else {
            users = userRepository.findAll();
        }

        return users.stream().map(UserDTO::fromEntity).collect(Collectors.toList());
    }

    public void blockUser(String userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setStatus(User.Status.BLOCKED);
        userRepository.save(user);
    }

    public void unblockUser(String userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setStatus(User.Status.ACTIVE);
        userRepository.save(user);
    }
}
