package com.example.FoodDelivery.controller;

import com.example.FoodDelivery.service.RestaurantAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/restaurantsauth")
@CrossOrigin
public class RestaurantAuthController {

    @Autowired
    private RestaurantAuthService restaurantAuthService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, Object> request) {
        try {
            String name        = (String) request.get("restaurant_name");
            String email       = (String) request.get("email");
            String phone       = (String) request.get("phone");
            String password    = (String) request.get("password");
            String cuisineType = (String) request.get("cuisine_type");
            String openingTime = (String) request.get("openingtime");
            String closingTime = (String) request.get("closingtime");
            String streetAddr  = (String) request.get("street_address");
            String city        = (String) request.get("city");
            String pincode     = (String) request.get("pincode");
            String imageUrl    = (String) request.get("image_url");

            Object latRaw = request.get("lat");
            Object longRaw = request.get("long");
            Double lat  = latRaw  != null ? Double.parseDouble(latRaw.toString())  : null;
            Double lng  = longRaw != null ? Double.parseDouble(longRaw.toString()) : null;

            restaurantAuthService.registerRestaurant(
                name, email, phone, password, cuisineType,
                openingTime, closingTime, streetAddr, city, pincode, lat, lng, imageUrl
            );

            return ResponseEntity.status(201).body(Map.of("msg", "Registration Successful"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("msg", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        try {
            String email    = request.get("email");
            String password = request.get("password");
            String token = restaurantAuthService.loginRestaurant(email, password);
            return ResponseEntity.ok(Map.of("msg", "Login Successful", "token", token));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("msg", e.getMessage()));
        }
    }
}
