package com.evskor.repository;

import com.evskor.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    // All reviews ordered by newest first
    List<Review> findAllByOrderByCreatedAtDesc();

    // Dynamic case-insensitive address search
    List<Review> findByAddressContainingIgnoreCaseOrderByCreatedAtDesc(String address);

    // Reviews owned by a specific user
    List<Review> findByUser_IdOrderByCreatedAtDesc(Long userId);

    // Optional JPQL example (kept for reference / documentation)
    @Query("SELECT r FROM Review r WHERE LOWER(r.address) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY r.createdAt DESC")
    List<Review> searchByAddress(@Param("keyword") String keyword);
}
