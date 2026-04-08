package com.foodshare.controller;

import com.foodshare.dto.CreateFoodPostRequest;
import com.foodshare.dto.FoodPostDTO;
import com.foodshare.service.FoodPostService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/food")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "${cors.allowed-origins}")
public class FoodController {
    private final FoodPostService foodPostService;

    @PostMapping
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<?> createFoodPost(
            @Valid @RequestBody CreateFoodPostRequest request,
            @RequestAttribute("userId") String userId) {
        try {
            FoodPostDTO foodPost = foodPostService.createFoodPost(request, userId);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Food post created successfully", "foodPost", foodPost));
        } catch (Exception e) {
            log.error("Create food post error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Failed to create food post"));
        }
    }

    @GetMapping
    public ResponseEntity<?> getFoodPosts(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String donorId) {
        try {
            List<FoodPostDTO> posts = foodPostService.getAllFoodPosts(status, location, category, donorId);
            return ResponseEntity.ok(Map.of("foodPosts", posts, "total", posts.size()));
        } catch (Exception e) {
            log.error("Get food posts error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Failed to retrieve food posts"));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getFoodPostById(@PathVariable String id) {
        try {
            FoodPostDTO post = foodPostService.getFoodPostById(id);
            return ResponseEntity.ok(Map.of("foodPost", post));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            log.error("Get food post error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Failed to retrieve food post"));
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateFoodPostStatus(
            @PathVariable String id,
            @RequestBody Map<String, String> request,
            @RequestAttribute("userId") String userId) {
        try {
            String status = request.get("status");
            foodPostService.updateFoodPostStatus(id, status);
            return ResponseEntity.ok(Map.of("message", "Food post status updated successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            log.error("Update food post error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Failed to update food post"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFoodPost(
            @PathVariable String id,
            @RequestAttribute("userId") String userId,
            @RequestAttribute("userRole") String userRole) {
        try {
            foodPostService.deleteFoodPost(id, userId, userRole);
            return ResponseEntity.ok(Map.of("message", "Food post deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            log.error("Delete food post error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Failed to delete food post"));
        }
    }
}
