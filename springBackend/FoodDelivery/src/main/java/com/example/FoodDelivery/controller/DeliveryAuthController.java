package com.example.FoodDelivery.controller;

import com.example.FoodDelivery.service.DeliveryAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/deliveryauth")
@CrossOrigin
public class DeliveryAuthController {

    @Autowired
    private DeliveryAuthService deliveryAuthService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> request) {
        try {
            String name = request.get("name");
            String email = request.get("email");
            String password = request.get("password");
            String phone = request.get("phone");
            
            deliveryAuthService.registerDeliveryPartner(name, email, password, phone);

            return ResponseEntity.status(201).body(Map.of("msg", "Delivery Partner Registration Successful"));
        } catch (Exception e) {
            String errorMsg = e.getMessage();
            if (errorMsg != null && (errorMsg.contains("SQL") || errorMsg.contains("ConstraintViolation") || errorMsg.contains("jdbc") || errorMsg.contains("violates"))) {
                errorMsg = "An error occurred during registration. Please try again.";
            }
            return ResponseEntity.badRequest().body(Map.of("msg", errorMsg));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, Object> request) {
        try {
            String email = (String) request.get("email");
            String password = (String) request.get("password");
            
            Double lat = null;
            Double lng = null;
            if (request.get("lat") != null) {
                lat = Double.parseDouble(request.get("lat").toString());
            }
            if (request.get("long") != null) {
                lng = Double.parseDouble(request.get("long").toString());
            }

            String token = deliveryAuthService.loginDeliveryPartner(email, password, lat, lng);
            return ResponseEntity.ok(Map.of("msg", "Login Successful", "token", token));
        } catch (Exception e) {
            String errorMsg = e.getMessage();
            if (errorMsg != null && (errorMsg.contains("SQL") || errorMsg.contains("jdbc") || errorMsg.contains("violates"))) {
                errorMsg = "An error occurred during login. Please try again.";
            }
            return ResponseEntity.badRequest().body(Map.of("msg", errorMsg));
        }
    }
}
