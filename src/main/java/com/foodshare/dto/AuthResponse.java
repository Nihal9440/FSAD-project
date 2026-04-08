package com.foodshare.dto;

import com.foodshare.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String message;
    private String token;
    private UserDTO user;

    public static AuthResponse ofSuccess(String token, User user) {
        return new AuthResponse(
            "Login successful",
            token,
            UserDTO.fromEntity(user)
        );
    }

    public static AuthResponse ofRegistration(String token, User user) {
        return new AuthResponse(
            "Registration successful",
            token,
            UserDTO.fromEntity(user)
        );
    }
}
