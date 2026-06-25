package com.backend.bitezzaa.controller;

import com.backend.bitezzaa.entity.Review;
import com.backend.bitezzaa.entity.AppUser;
import com.backend.bitezzaa.repository.ReviewRepository;
import com.backend.bitezzaa.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ReviewController {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllReviews() {
        List<Map<String, Object>> reviews = reviewRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(review -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", review.getId().toString());
                    map.put("rating", review.getRating());
                    map.put("comment", review.getComment());
                    map.put("createdAt", review.getCreatedAt());

                    if (review.getUser() != null) {
                        map.put("userEmail", review.getUser().getEmail());
                        map.put("userName", review.getUser().getFullName());
                        map.put("userAvatar", review.getUser().getAvatarUrl() != null ? review.getUser().getAvatarUrl() : "");
                    }
                    return map;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(reviews);
    }

    @PostMapping
    public ResponseEntity<?> addReview(@AuthenticationPrincipal String email, @RequestBody Map<String, Object> request) {
        if (email == null || email.equals("anonymousUser")) {
            return ResponseEntity.status(401).body("Unauthorized. Please login first.");
        }

        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        int rating = Integer.parseInt(request.get("rating").toString());
        String comment = request.get("comment").toString();

        if (rating < 1 || rating > 5) {
            return ResponseEntity.badRequest().body("Rating must be between 1 and 5 stars.");
        }

        Review review = Review.builder()
                .user(user)
                .rating(rating)
                .comment(comment)
                .build();

        review = reviewRepository.save(review);

        Map<String, Object> response = new HashMap<>();
        response.put("id", review.getId().toString());
        response.put("rating", review.getRating());
        response.put("comment", review.getComment());
        response.put("userName", user.getFullName());
        response.put("userEmail", user.getEmail());
        response.put("userAvatar", user.getAvatarUrl() != null ? user.getAvatarUrl() : "");

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteReview(@AuthenticationPrincipal String email, @PathVariable UUID id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        if (!review.getUser().getEmail().equals(email)) {
            return ResponseEntity.status(403).body("Forbidden! You can only delete your own reviews.");
        }

        reviewRepository.delete(review);
        return ResponseEntity.ok(Map.of("message", "Review deleted successfully"));
    }
}