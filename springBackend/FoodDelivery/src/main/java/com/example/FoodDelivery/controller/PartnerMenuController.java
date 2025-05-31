package com.example.FoodDelivery.controller;

import com.example.FoodDelivery.service.PartnerMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/partner")
@CrossOrigin
public class PartnerMenuController {

    @Autowired
    private PartnerMenuService partnerMenuService;

    private Long getRestaurantId() {
        String principal = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Long.parseLong(principal);
    }

    @GetMapping("/menu")
    public ResponseEntity<?> getMenuItems() {
        try {
            return ResponseEntity.ok(partnerMenuService.getMenuItems(getRestaurantId()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("msg", e.getMessage()));
        }
    }

    @PostMapping("/menu")
    public ResponseEntity<?> createMenuItem(
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("category") String category,
            @RequestParam("price") Double price,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        try {
            return ResponseEntity.status(201).body(partnerMenuService.createMenuItem(getRestaurantId(), name, description, category, price, image));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("msg", e.getMessage()));
        }
    }

    @PutMapping("/menu/{id}")
    public ResponseEntity<?> updateMenuItem(
            @PathVariable Long id,
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("category") String category,
            @RequestParam("price") Double price,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        try {
            return ResponseEntity.ok(partnerMenuService.updateMenuItem(getRestaurantId(), id, name, description, category, price, image));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("msg", e.getMessage()));
        }
    }

    @DeleteMapping("/menu/{id}")
    public ResponseEntity<?> deleteMenuItem(@PathVariable Long id) {
        try {
            partnerMenuService.deleteMenuItem(getRestaurantId(), id);
            return ResponseEntity.ok(Map.of("msg", "Item deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("msg", e.getMessage()));
        }
    }

    @PatchMapping("/menu/{id}/toggle")
    public ResponseEntity<?> toggleItemStock(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(partnerMenuService.toggleItemStock(getRestaurantId(), id));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("msg", e.getMessage()));
        }
    }

    @GetMapping("/item/features/{itemId}")
    public ResponseEntity<?> getItemFeatures(@PathVariable Long itemId) {
        try {
            return ResponseEntity.ok(partnerMenuService.getItemFeatures(getRestaurantId(), itemId));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("msg", e.getMessage()));
        }
    }

    @PutMapping("/item/features")
    public ResponseEntity<?> upsertItemFeatures(@RequestBody Map<String, Object> payload) {
        try {
            Long itemId = Long.valueOf(payload.get("item_id").toString());
            int spiciness = Integer.parseInt(payload.get("spiciness").toString());
            double sweetness = Double.parseDouble(payload.get("sweetness").toString());
            double acidity = Double.parseDouble(payload.get("acidity").toString());
            double savoriness = Double.parseDouble(payload.get("savoriness").toString());
            String mainProtein = payload.get("main_protein") != null ? payload.get("main_protein").toString() : null;
            String cookingMethod = payload.get("cooking_method") != null ? payload.get("cooking_method").toString() : null;

            partnerMenuService.upsertItemFeatures(getRestaurantId(), itemId, spiciness, sweetness, acidity, savoriness, mainProtein, cookingMethod);
            return ResponseEntity.ok(Map.of("msg", "Taste features saved/updated for item ID: " + itemId));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("msg", e.getMessage()));
        }
    }
}
