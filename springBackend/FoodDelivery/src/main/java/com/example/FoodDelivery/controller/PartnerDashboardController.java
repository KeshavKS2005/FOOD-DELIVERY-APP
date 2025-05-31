package com.example.FoodDelivery.controller;

import com.example.FoodDelivery.service.PartnerDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/partner")
@CrossOrigin
public class PartnerDashboardController {

    @Autowired
    private PartnerDashboardService partnerDashboardService;

    private Long getRestaurantId() {
        String principal = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Long.parseLong(principal);
    }

    @GetMapping("/dashboard-data")
    public ResponseEntity<?> getDashboardData() {
        try {
            return ResponseEntity.ok(partnerDashboardService.getDashboardData(getRestaurantId()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("msg", e.getMessage()));
        }
    }

    @PatchMapping("/toggle-status")
    public ResponseEntity<?> toggleStatus() {
        try {
            boolean newStatus = partnerDashboardService.toggleStatus(getRestaurantId());
            return ResponseEntity.ok(Map.of("msg", "Status updated", "isAcceptingOrders", newStatus));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("msg", e.getMessage()));
        }
    }
}
