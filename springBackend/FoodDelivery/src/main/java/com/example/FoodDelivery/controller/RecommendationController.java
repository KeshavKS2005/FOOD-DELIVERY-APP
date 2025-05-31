package com.example.FoodDelivery.controller;

import com.example.FoodDelivery.dto.RecommendationDTO;
import com.example.FoodDelivery.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    @GetMapping("/taste-twins")
    public ResponseEntity<?> getTasteTwinRecommendations(
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng) {
 
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || auth.getPrincipal() == null) {
            return ResponseEntity.status(401).body("Authentication required for recommendations.");
        }

        try {
            UUID customerId = UUID.fromString(auth.getPrincipal().toString());
            List<RecommendationDTO> recommendations = recommendationService.getTasteTwinRecommendations(customerId, lat, lng);
            return ResponseEntity.ok(recommendations);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401).body("Invalid authentication token.");
        } catch (Exception e) {
            System.err.println("Taste Twin Recommendation Error: " + e.getMessage());
            return ResponseEntity.internalServerError().body("Server error during recommendation processing.");
        }
    }
}
