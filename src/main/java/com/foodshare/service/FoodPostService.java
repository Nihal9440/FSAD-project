package com.foodshare.service;

import com.foodshare.dto.CreateFoodPostRequest;
import com.foodshare.dto.FoodPostDTO;
import com.foodshare.entity.FoodPost;
import com.foodshare.entity.User;
import com.foodshare.repository.FoodPostRepository;
import com.foodshare.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FoodPostService {
    private final FoodPostRepository foodPostRepository;
    private final UserRepository userRepository;

    public FoodPostDTO createFoodPost(CreateFoodPostRequest request, String donorId) {
        User donor = userRepository.findById(donorId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        FoodPost foodPost = new FoodPost();
        foodPost.setId("f_" + System.currentTimeMillis());
        foodPost.setDonorId(donorId);
        foodPost.setDonorName(donor.getName());
        foodPost.setFoodName(request.getFoodName());
        foodPost.setQuantity(request.getQuantity());
        foodPost.setLocation(request.getLocation());
        foodPost.setCategory(request.getCategory());
        foodPost.setImage(request.getImage() != null ? request.getImage() :
            "https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=400&h=300&fit=crop");
        foodPost.setExpiryTime(request.getExpiryTime());
        foodPost.setStatus(FoodPost.Status.AVAILABLE);

        FoodPost saved = foodPostRepository.save(foodPost);
        return toDTO(saved);
    }

    public List<FoodPostDTO> getAllFoodPosts(String status, String location, String category, String donorId) {
        List<FoodPost> posts;

        if (status != null && location != null && category != null) {
            posts = foodPostRepository.findAll().stream()
                .filter(p -> p.getStatus().name().equals(status.toUpperCase()))
                .filter(p -> p.getLocation().equals(location))
                .filter(p -> p.getCategory().equals(category))
                .filter(p -> donorId == null || p.getDonorId().equals(donorId))
                .collect(Collectors.toList());
        } else if (status != null) {
            posts = foodPostRepository.findByStatus(FoodPost.Status.valueOf(status.toUpperCase()));
        } else if (location != null) {
            posts = foodPostRepository.findByLocation(location);
        } else if (category != null) {
            posts = foodPostRepository.findByCategory(category);
        } else if (donorId != null) {
            posts = foodPostRepository.findByDonorId(donorId);
        } else {
            posts = foodPostRepository.findAll();
        }

        return posts.stream().map(this::toDTO).collect(Collectors.toList());
    }

    public FoodPostDTO getFoodPostById(String id) {
        FoodPost foodPost = foodPostRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Food post not found"));
        return toDTO(foodPost);
    }

    public void updateFoodPostStatus(String id, String status) {
        FoodPost foodPost = foodPostRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Food post not found"));

        foodPost.setStatus(FoodPost.Status.valueOf(status.toUpperCase().replace("-", "_")));
        foodPostRepository.save(foodPost);
    }

    public void deleteFoodPost(String id, String userId, String userRole) {
        FoodPost foodPost = foodPostRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Food post not found"));

        if (!foodPost.getDonorId().equals(userId) && !"admin".equalsIgnoreCase(userRole)) {
            throw new IllegalArgumentException("Not authorized to delete this post");
        }

        foodPostRepository.deleteById(id);
    }

    private FoodPostDTO toDTO(FoodPost post) {
        return new FoodPostDTO(
            post.getId(),
            post.getDonorId(),
            post.getDonorName(),
            post.getFoodName(),
            post.getQuantity(),
            post.getLocation(),
            post.getCategory(),
            post.getImage(),
            post.getExpiryTime(),
            post.getStatus().name().toLowerCase().replace("_", "-"),
            post.getCreatedAt()
        );
    }
}
