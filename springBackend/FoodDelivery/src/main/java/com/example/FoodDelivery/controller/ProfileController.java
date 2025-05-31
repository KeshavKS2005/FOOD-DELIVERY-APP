package com.example.FoodDelivery.controller;

import com.example.FoodDelivery.entity.Customer;
import com.example.FoodDelivery.service.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/profile")
public class ProfileController {

    @Autowired
    private ProfileService profileService;

    @GetMapping
    public ResponseEntity<?> getProfile() {
        try {
            Customer customer = profileService.getCustomerFromContext();
            Map<String, Object> profile = new HashMap<>();
            profile.put("customer_name", customer.getCustomer_name());
            profile.put("email", customer.getEmail());
            profile.put("phone", customer.getPhone());
            profile.put("address", customer.getAddress());
            profile.put("pincode", customer.getPincode());
            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("msg", e.getMessage());
            return ResponseEntity.status(401).body(error);
        }
    }

    @PutMapping
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, String> updates) {
        try {
            Customer updatedCustomer = profileService.updateCustomerProfile(updates);
            Map<String, Object> response = new HashMap<>();
            response.put("msg", "Profile updated successfully.");
            
            Map<String, Object> user = new HashMap<>();
            user.put("customer_name", updatedCustomer.getCustomer_name());
            user.put("email", updatedCustomer.getEmail());
            user.put("phone", updatedCustomer.getPhone());
            user.put("address", updatedCustomer.getAddress());
            user.put("pincode", updatedCustomer.getPincode());
            
            response.put("user", user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(400).body(error);
        }
    }
}
