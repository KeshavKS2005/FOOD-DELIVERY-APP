package com.example.FoodDelivery.controller;

import com.example.FoodDelivery.dto.FoodItemDTO;
import com.example.FoodDelivery.dto.SearchFoodDTO;
import com.example.FoodDelivery.service.FoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/foods")
public class FoodController {

    @Autowired
    private FoodService foodService;

    @GetMapping("/all")
    public ResponseEntity<?> getAllNearbyFoods(
            @RequestParam(required = true) Double lat,
            @RequestParam(required = true) Double lng,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "30") int size) {
        
        try {
            if (lat == null || lng == null) {
                return ResponseEntity.badRequest().body("Latitude and Longitude are mandatory.");
            }
            List<FoodItemDTO> results = foodService.getNearbyFoods(lat, lng, page, size);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("An error occurred while fetching foods.");
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchFoods(
            @RequestParam(required = true) Double lat,
            @RequestParam(required = true) Double lng,
            @RequestParam(required = true, name = "q") String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        try {
            if (lat == null || lng == null || keyword == null || keyword.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Latitude, Longitude, and search query are mandatory.");
            }
            List<SearchFoodDTO> results = foodService.searchNearbyFoods(lat, lng, keyword.trim(), page, size);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("An error occurred while searching foods.");
        }
    }
}
