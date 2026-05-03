package com.evskor.controller;

import com.evskor.config.SessionUtils;
import com.evskor.entity.Review;
import com.evskor.entity.User;
import com.evskor.service.ReviewService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // ---------------- HOME / SEARCH ----------------
    @GetMapping({"/", "/reviews"})
    public String index(@RequestParam(value = "q", required = false) String keyword,
                        HttpSession session,
                        Model model) {
        List<Review> reviews = reviewService.search(keyword);
        model.addAttribute("reviews", reviews);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("currentUser", SessionUtils.currentUser(session));
        return "index";
    }

    // ---------------- IMAGE STREAM (BLOB -> response) ----------------
    @GetMapping("/reviews/{id}/image")
    public ResponseEntity<byte[]> getImage(@PathVariable Long id) {
        return reviewService.findById(id)
                .filter(r -> r.getImageBlob() != null && r.getImageBlob().length > 0)
                .map(r -> {
                    String ct = r.getImageContentType();
                    MediaType mt = (ct == null || ct.isBlank()) ? MediaType.IMAGE_JPEG : MediaType.parseMediaType(ct);
                    return ResponseEntity.ok()
                            .contentType(mt)
                            .header(HttpHeaders.CACHE_CONTROL, "max-age=3600")
                            .body(r.getImageBlob());
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // ---------------- DETAILS ----------------
    @GetMapping("/reviews/{id}/details")
    public String details(@PathVariable Long id, HttpSession session, Model model, RedirectAttributes ra) {
        return reviewService.findById(id).map(review -> {
            model.addAttribute("review", review);
            User current = SessionUtils.currentUser(session);
            model.addAttribute("currentUser", current);
            model.addAttribute("isOwner", current != null && current.getId().equals(review.getUser().getId()));
            return "details";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Review not found.");
            return "redirect:/";
        });
    }

    // ---------------- MY REVIEWS ----------------
    @GetMapping("/my-reviews")
    public String myReviews(HttpSession session, Model model) {
        User current = SessionUtils.currentUser(session);
        model.addAttribute("currentUser", current);
        model.addAttribute("reviews", reviewService.findByUser(current.getId()));
        model.addAttribute("keyword", "");
        model.addAttribute("mine", true);
        return "index";
    }

    // ---------------- CREATE ----------------
    @GetMapping("/reviews/new")
    public String newForm(HttpSession session, Model model) {
        model.addAttribute("review", new Review());
        model.addAttribute("currentUser", SessionUtils.currentUser(session));
        return "create";
    }

    @PostMapping("/reviews/create")
    public String create(@ModelAttribute Review review,
                         @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                         HttpSession session,
                         RedirectAttributes ra) {
        try {
            User current = SessionUtils.currentUser(session);
            Review saved = reviewService.create(review, imageFile, current);
            ra.addFlashAttribute("success", "Review created successfully.");
            return "redirect:/reviews/" + saved.getId() + "/details";
        } catch (IOException | IllegalArgumentException ex) {
            ra.addFlashAttribute("error", "Could not create review: " + ex.getMessage());
            return "redirect:/reviews/new";
        }
    }

    // ---------------- EDIT ----------------
    @GetMapping("/reviews/{id}/edit")
    public String editForm(@PathVariable Long id, HttpSession session, Model model, RedirectAttributes ra) {
        User current = SessionUtils.currentUser(session);
        return reviewService.findById(id).map(review -> {
            if (!review.getUser().getId().equals(current.getId())) {
                ra.addFlashAttribute("error", "You cannot edit a review that isn't yours.");
                return "redirect:/";
            }
            model.addAttribute("review", review);
            model.addAttribute("currentUser", current);
            return "edit";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Review not found.");
            return "redirect:/";
        });
    }

    @PostMapping("/reviews/{id}/update")
    public String update(@PathVariable Long id,
                         @ModelAttribute Review form,
                         @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                         HttpSession session,
                         RedirectAttributes ra) {
        try {
            User current = SessionUtils.currentUser(session);
            reviewService.update(id, form, imageFile, current);
            ra.addFlashAttribute("success", "Review updated.");
            return "redirect:/reviews/" + id + "/details";
        } catch (SecurityException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/";
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Could not update review: " + ex.getMessage());
            return "redirect:/reviews/" + id + "/edit";
        }
    }

    // ---------------- DELETE ----------------
    @PostMapping("/reviews/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        try {
            User current = SessionUtils.currentUser(session);
            reviewService.delete(id, current);
            ra.addFlashAttribute("success", "Review deleted.");
        } catch (SecurityException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Could not delete review: " + ex.getMessage());
        }
        return "redirect:/";
    }
}
