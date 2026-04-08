package com.foodshare.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "food_posts", indexes = {
        @Index(name = "idx_donor_id", columnList = "donorId"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_location", columnList = "location")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FoodPost {
    @Id
    private String id;

    @Column(nullable = false)
    private String donorId;

    @Column(nullable = false)
    private String donorName;

    @Column(nullable = false)
    private String foodName;

    @Column(nullable = false)
    private String quantity;

    @Column(nullable = false)
    private String location;

    @Column
    private String category;

    @Column(columnDefinition = "LONGTEXT")
    private String image;

    @Column
    private LocalDateTime expiryTime;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status = Status.AVAILABLE;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum Status {
        AVAILABLE, REQUESTED, PICKED_UP, COMPLETED
    }
}
