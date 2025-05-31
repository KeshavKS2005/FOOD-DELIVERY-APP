package com.example.FoodDelivery.controller;

import com.example.FoodDelivery.dto.RestaurantDTO;
import com.example.FoodDelivery.dto.SearchSuggestionDTO;
import com.example.FoodDelivery.service.RestaurantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    @Autowired
    private RestaurantService restaurantService;

    @GetMapping("/all")
    public ResponseEntity<?> getAllRestaurants(
            @RequestParam(required = true) Double lat,
            @RequestParam(required = true) Double lng,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        try {
            if (lat == null || lng == null) {
                return ResponseEntity.badRequest().body("Latitude and Longitude are mandatory.");
            }
            List<RestaurantDTO> restaurants = restaurantService.getNearbyRestaurants(lat, lng, page, size);
            return ResponseEntity.ok(restaurants);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("An error occurred while fetching restaurants.");
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchRestaurants(
            @RequestParam(required = true) Double lat,
            @RequestParam(required = true) Double lng,
            @RequestParam(required = true, name = "q") String keyword) {
        
        try {
            if (lat == null || lng == null || keyword == null || keyword.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Latitude, Longitude, and search query are mandatory.");
            }
            List<SearchSuggestionDTO> results = restaurantService.searchNearbyRestaurants(lat, lng, keyword.trim());
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("An error occurred while searching restaurants.");
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getRestaurantMenu(@org.springframework.web.bind.annotation.PathVariable Long id) {
        try {
            return ResponseEntity.ok(restaurantService.getRestaurantMenu(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }
}
