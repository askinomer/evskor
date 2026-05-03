package com.evskor.service;

import com.evskor.entity.Review;
import com.evskor.entity.User;
import com.evskor.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    // ---------------- READ ----------------
    public List<Review> findAll() {
        return reviewRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Review> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        return reviewRepository.findByAddressContainingIgnoreCaseOrderByCreatedAtDesc(keyword.trim());
    }

    public Optional<Review> findById(Long id) {
        return reviewRepository.findById(id);
    }

    public List<Review> findByUser(Long userId) {
        return reviewRepository.findByUser_IdOrderByCreatedAtDesc(userId);
    }

    // ---------------- CREATE ----------------
    @Transactional
    public Review create(Review review, MultipartFile imageFile, User owner) throws IOException {
        review.setUser(owner);
        attachImageIfPresent(review, imageFile);
        return reviewRepository.save(review);
    }

    // ---------------- UPDATE ----------------
    @Transactional
    public Review update(Long id, Review form, MultipartFile imageFile, User currentUser) throws IOException {
        Review existing = reviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Review not found: " + id));

        ensureOwnership(existing, currentUser);

        existing.setAddress(form.getAddress());
        existing.setDescription(form.getDescription());
        existing.setRating(form.getRating());

        // Only replace image if a new one was uploaded
        attachImageIfPresent(existing, imageFile);

        return reviewRepository.save(existing);
    }

    // ---------------- DELETE ----------------
    @Transactional
    public void delete(Long id, User currentUser) {
        Review existing = reviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Review not found: " + id));
        ensureOwnership(existing, currentUser);
        reviewRepository.delete(existing);
    }

    // ---------------- HELPERS ----------------
    private void attachImageIfPresent(Review review, MultipartFile imageFile) throws IOException {
        if (imageFile != null && !imageFile.isEmpty()) {
            String contentType = imageFile.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new IllegalArgumentException("Uploaded file must be an image.");
            }
            review.setImageBlob(imageFile.getBytes());
            review.setImageContentType(contentType);
        }
    }

    private void ensureOwnership(Review review, User currentUser) {
        if (currentUser == null || !review.getUser().getId().equals(currentUser.getId())) {
            throw new SecurityException("You are not allowed to modify this review.");
        }
    }
}
