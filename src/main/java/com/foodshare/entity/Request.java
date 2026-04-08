package com.foodshare.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "requests", indexes = {
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_ngo_id", columnList = "ngoId"),
        @Index(name = "idx_donor_id", columnList = "donorId")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Request {
    @Id
    private String id;

    @Column(nullable = false)
    private String foodPostId;

    @Column(nullable = false)
    private String donorId;

    @Column(nullable = false)
    private String ngoId;

    @Column(nullable = false)
    private String ngoName;

    @Column(columnDefinition = "LONGTEXT")
    private String message;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;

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
        PENDING, APPROVED, REJECTED, PICKED_UP, COMPLETED
    }
}
