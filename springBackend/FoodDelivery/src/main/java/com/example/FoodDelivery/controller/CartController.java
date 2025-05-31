package com.example.FoodDelivery.controller;

import com.example.FoodDelivery.dto.CartRequestDTO;
import com.example.FoodDelivery.dto.CartResponseDTO;
import com.example.FoodDelivery.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin
public class CartController {

    @Autowired
    private CartService cartService;

    private String getCustomerId() {
        return (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @PostMapping("/add")
    public ResponseEntity<?> addItemToCart(@RequestBody CartRequestDTO request) {
        if (request.getItem_id() == null) {
            return ResponseEntity.badRequest().body(Map.of("msg", "Missing item ID."));
        }
        if (request.getLatitude() == null || request.getLongitude() == null) {
            return ResponseEntity.badRequest().body(Map.of("msg", "Missing location (latitude and longitude)."));
        }
        try {
            int quantity = request.getQuantity() != null ? request.getQuantity() : 1;
            cartService.addItemToCart(getCustomerId(), request.getItem_id(), quantity, request.getLatitude(), request.getLongitude());
            return ResponseEntity.ok(Map.of("msg", "Item successfully added to cart."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("msg", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getCartDetails() {
        try {
            CartResponseDTO cart = cartService.getCartDetails(getCustomerId());
            if (cart == null) {
                return ResponseEntity.ok(Map.of("msg", "Cart is empty.", "items", Collections.emptyList()));
            }
            return ResponseEntity.ok(cart);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.ok(Map.of("msg", "Cart is empty.", "items", Collections.emptyList()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("msg", "Server Error while fetching cart."));
        }
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateCartItemQuantity(@RequestBody CartRequestDTO request) {
        if (request.getItem_id() == null || request.getQuantity() == null || request.getQuantity() < 1) {
            return ResponseEntity.badRequest().body(Map.of("msg", "Missing item ID or invalid quantity."));
        }
        try {
            cartService.updateCartItemQuantity(getCustomerId(), request.getItem_id(), request.getQuantity());
            return ResponseEntity.ok(Map.of("msg", "Quantity updated successfully."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("msg", e.getMessage()));
        }
    }

    @DeleteMapping("/item/{itemId}")
    public ResponseEntity<?> removeCartItem(@PathVariable Long itemId) {
        try {
            cartService.removeCartItem(getCustomerId(), itemId);
            return ResponseEntity.ok(Map.of("msg", "Item removed successfully."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("msg", e.getMessage()));
        }
    }

    @DeleteMapping("/clear")
    public ResponseEntity<?> clearCustomerCart() {
        try {
            cartService.clearCustomerCart(getCustomerId());
            return ResponseEntity.ok(Map.of("msg", "Cart successfully cleared."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("msg", e.getMessage()));
        }
    }
}
