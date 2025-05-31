package com.example.FoodDelivery.controller;

import com.example.FoodDelivery.service.CloudinaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/upload")
@CrossOrigin
public class UploadController {

    @Autowired
    private CloudinaryService cloudinaryService;

    @PostMapping("/restaurant-image")
    public ResponseEntity<?> uploadRestaurantImage(@RequestParam("file") MultipartFile file) {
        try {
            String secureUrl = cloudinaryService.uploadImage(file, "restaurants");
            return ResponseEntity.ok(Map.of("url", secureUrl));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("msg", e.getMessage()));
        }
    }
}
