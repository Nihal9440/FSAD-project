package com.foodshare.controller;

import com.foodshare.dto.CreateRequestRequest;
import com.foodshare.dto.RequestDTO;
import com.foodshare.service.RequestService;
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
@RequestMapping("/api/requests")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "${cors.allowed-origins}")
public class RequestController {
    private final RequestService requestService;

    @PostMapping
    @PreAuthorize("hasRole('NGO')")
    public ResponseEntity<?> createRequest(
            @Valid @RequestBody CreateRequestRequest request,
            @RequestAttribute("userId") String ngoId) {
        try {
            RequestDTO createdRequest = requestService.createRequest(request, ngoId);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Request created successfully", "request", createdRequest));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            log.error("Create request error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Failed to create request"));
        }
    }

    @GetMapping
    public ResponseEntity<?> getRequests(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String ngoId,
            @RequestParam(required = false) String donorId,
            @RequestParam(required = false) String foodPostId) {
        try {
            List<RequestDTO> requests = requestService.getRequests(status, ngoId, donorId, foodPostId);
            return ResponseEntity.ok(Map.of("requests", requests, "total", requests.size()));
        } catch (Exception e) {
            log.error("Get requests error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Failed to retrieve requests"));
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateRequestStatus(
            @PathVariable String id,
            @RequestBody Map<String, String> request) {
        try {
            String status = request.get("status");
            requestService.updateRequestStatus(id, status);
            return ResponseEntity.ok(Map.of("message", "Request status updated successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            log.error("Update request error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Failed to update request"));
        }
    }
}
