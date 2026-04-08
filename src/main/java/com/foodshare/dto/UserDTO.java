package com.foodshare.dto;

import com.foodshare.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private String id;
    private String name;
    private String email;
    private String phone;
    private String role;
    private String status;
    private LocalDate joinedDate;

    public static UserDTO fromEntity(User user) {
        return new UserDTO(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getPhone(),
            user.getRole().name().toLowerCase(),
            user.getStatus().name().toLowerCase(),
            user.getJoinedDate()
        );
    }
}
