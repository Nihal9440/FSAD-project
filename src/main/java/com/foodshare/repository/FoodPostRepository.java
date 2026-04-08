package com.foodshare.repository;

import com.foodshare.entity.FoodPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FoodPostRepository extends JpaRepository<FoodPost, String> {
    List<FoodPost> findByDonorId(String donorId);
    List<FoodPost> findByStatus(FoodPost.Status status);
    List<FoodPost> findByLocation(String location);
    List<FoodPost> findByCategory(String category);
    List<FoodPost> findByStatusAndLocation(FoodPost.Status status, String location);
    List<FoodPost> findByStatusAndCategory(FoodPost.Status status, String category);
}
