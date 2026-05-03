package com.evskor.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Address is required")
    @Size(max = 255)
    @Column(nullable = false, length = 255)
    private String address;

    @NotBlank(message = "Description is required")
    @Size(max = 4000)
    @Column(nullable = false, length = 4000)
    private String description;

    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    @Column(nullable = false)
    private Integer rating;

    // ----- BLOB image stored directly in MySQL -----
    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "image_blob", columnDefinition = "LONGBLOB")
    private byte[] imageBlob;

    @Column(name = "image_content_type", length = 100)
    private String imageContentType;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Owner of the review
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    // -------- Constructors --------
    public Review() {}

    // -------- Getters & Setters --------
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public byte[] getImageBlob() { return imageBlob; }
    public void setImageBlob(byte[] imageBlob) { this.imageBlob = imageBlob; }

    public String getImageContentType() { return imageContentType; }
    public void setImageContentType(String imageContentType) { this.imageContentType = imageContentType; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    // Helper to know whether image exists (used in Thymeleaf)
    public boolean isHasImage() {
        return imageBlob != null && imageBlob.length > 0;
    }
}
