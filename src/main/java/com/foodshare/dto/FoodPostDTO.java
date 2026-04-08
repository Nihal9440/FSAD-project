package com.foodshare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FoodPostDTO {
    private String id;
    private String donorId;
    private String donorName;
    private String foodName;
    private String quantity;
    private String location;
    private String category;
    private String image;
    private LocalDateTime expiryTime;
    private String status;
    private LocalDateTime createdAt;
}
