package com.foodshare.service;

import com.foodshare.dto.CreateRequestRequest;
import com.foodshare.dto.RequestDTO;
import com.foodshare.entity.FoodPost;
import com.foodshare.entity.Request;
import com.foodshare.entity.User;
import com.foodshare.repository.FoodPostRepository;
import com.foodshare.repository.RequestRepository;
import com.foodshare.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RequestService {
    private final RequestRepository requestRepository;
    private final FoodPostRepository foodPostRepository;
    private final UserRepository userRepository;

    public RequestDTO createRequest(CreateRequestRequest requestDto, String ngoId) {
        FoodPost foodPost = foodPostRepository.findById(requestDto.getFoodPostId())
            .orElseThrow(() -> new IllegalArgumentException("Food post not found"));

        User ngo = userRepository.findById(ngoId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Request request = new Request();
        request.setId("req_" + System.currentTimeMillis());
        request.setFoodPostId(requestDto.getFoodPostId());
        request.setDonorId(foodPost.getDonorId());
        request.setNgoId(ngoId);
        request.setNgoName(ngo.getName());
        request.setMessage(requestDto.getMessage());
        request.setStatus(Request.Status.PENDING);

        Request saved = requestRepository.save(request);

        // Update food post status
        foodPost.setStatus(FoodPost.Status.REQUESTED);
        foodPostRepository.save(foodPost);

        return toDTO(saved);
    }

    public List<RequestDTO> getRequests(String status, String ngoId, String donorId, String foodPostId) {
        List<Request> requests;

        if (status != null) {
            requests = requestRepository.findByStatus(Request.Status.valueOf(status.toUpperCase().replace("-", "_")));
        } else if (ngoId != null) {
            requests = requestRepository.findByNgoId(ngoId);
        } else if (donorId != null) {
            requests = requestRepository.findByDonorId(donorId);
        } else if (foodPostId != null) {
            requests = requestRepository.findByFoodPostId(foodPostId);
        } else {
            requests = requestRepository.findAll();
        }

        return requests.stream().map(this::toDTO).collect(Collectors.toList());
    }

    public void updateRequestStatus(String id, String status) {
        Request request = requestRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Request not found"));

        Request.Status newStatus = Request.Status.valueOf(status.toUpperCase().replace("-", "_"));
        request.setStatus(newStatus);
        requestRepository.save(request);

        // Update related food post status
        FoodPost foodPost = foodPostRepository.findById(request.getFoodPostId()).orElse(null);
        if (foodPost != null) {
            switch (newStatus) {
                case APPROVED:
                    foodPost.setStatus(FoodPost.Status.REQUESTED);
                    break;
                case PICKED_UP:
                    foodPost.setStatus(FoodPost.Status.PICKED_UP);
                    break;
                case COMPLETED:
                    foodPost.setStatus(FoodPost.Status.COMPLETED);
                    break;
                case REJECTED:
                    foodPost.setStatus(FoodPost.Status.AVAILABLE);
                    break;
                default:
                    break;
            }
            foodPostRepository.save(foodPost);
        }
    }

    private RequestDTO toDTO(Request request) {
        return new RequestDTO(
            request.getId(),
            request.getFoodPostId(),
            request.getDonorId(),
            request.getNgoId(),
            request.getNgoName(),
            request.getMessage(),
            request.getStatus().name().toLowerCase().replace("_", "-"),
            request.getCreatedAt()
        );
    }
}
