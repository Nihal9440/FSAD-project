package com.foodshare.repository;

import com.foodshare.entity.Request;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RequestRepository extends JpaRepository<Request, String> {
    List<Request> findByNgoId(String ngoId);
    List<Request> findByDonorId(String donorId);
    List<Request> findByFoodPostId(String foodPostId);
    List<Request> findByStatus(Request.Status status);
    List<Request> findByNgoIdAndStatus(String ngoId, Request.Status status);
    List<Request> findByDonorIdAndStatus(String donorId, Request.Status status);
}
