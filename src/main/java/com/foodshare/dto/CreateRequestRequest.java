package com.foodshare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateRequestRequest {
    @NotBlank(message = "Food post ID is required")
    private String foodPostId;

    private String message;
}
