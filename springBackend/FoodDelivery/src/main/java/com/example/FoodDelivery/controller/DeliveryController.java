package com.example.FoodDelivery.controller;

import com.example.FoodDelivery.service.DeliveryService;
import com.example.FoodDelivery.service.AssignmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/delivery")
@CrossOrigin
public class DeliveryController {

    @Autowired
    private DeliveryService deliveryService;

    @Autowired
    private AssignmentService assignmentService;

    @GetMapping("/orders/active")
    public ResponseEntity<?> getActiveOrders(Authentication authentication) {
        try {
            Integer deliveryId = Integer.parseInt(authentication.getName());
            List<Map<String, Object>> orders = deliveryService.getActiveOrders(deliveryId);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("msg", e.getMessage()));
        }
    }

    @PostMapping("/orders/{orderId}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Integer orderId, @RequestBody Map<String, String> request, Authentication authentication) {
        try {
            Integer deliveryId = Integer.parseInt(authentication.getName());
            String status = request.get("status");
            if (status == null || status.isEmpty()) {
                throw new Exception("Status is required");
            }
            deliveryService.updateOrderStatus(orderId, deliveryId, status);
            return ResponseEntity.ok(Map.of("msg", "Order status updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("msg", e.getMessage()));
        }
    }

    @PostMapping("/orders/{orderId}/reject")
    public ResponseEntity<?> rejectOrder(@PathVariable Integer orderId, Authentication authentication) {
        try {
            Integer deliveryId = Integer.parseInt(authentication.getName());

            deliveryService.verifyOrderAssignment(orderId, deliveryId);

            assignmentService.handleRejection(orderId, deliveryId);

            return ResponseEntity.ok(Map.of("msg", "Order rejected. It will be assigned to another rider."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("msg", e.getMessage()));
        }
    }

    @PutMapping("/location")
    public ResponseEntity<?> updateLocation(@RequestBody Map<String, Object> request, Authentication authentication) {
        try {
            Integer deliveryId = Integer.parseInt(authentication.getName());
            if (!request.containsKey("lat") || !request.containsKey("long")) {
                throw new Exception("lat and long are required");
            }
            Double lat = ((Number) request.get("lat")).doubleValue();
            Double lng = ((Number) request.get("long")).doubleValue();
            
            deliveryService.updateLocation(deliveryId, lat, lng);
            return ResponseEntity.ok(Map.of("msg", "Location updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("msg", e.getMessage()));
        }
    }

    @PutMapping("/availability")
    public ResponseEntity<?> toggleAvailability(@RequestBody Map<String, Object> request, Authentication authentication) {
        try {
            Integer deliveryId = Integer.parseInt(authentication.getName());
            if (!request.containsKey("is_available")) {
                throw new Exception("is_available is required");
            }
            Boolean isAvailable = (Boolean) request.get("is_available");
            
            deliveryService.toggleAvailability(deliveryId, isAvailable);
            return ResponseEntity.ok(Map.of("msg", "Availability updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("msg", e.getMessage()));
        }
    }
}
