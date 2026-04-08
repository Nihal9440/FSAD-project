package com.foodshare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequestDTO {
    private String id;
    private String foodPostId;
    private String donorId;
    private String ngoId;
    private String ngoName;
    private String message;
    private String status;
    private LocalDateTime createdAt;
}
