package com.example.FoodDelivery.controller;

import com.example.FoodDelivery.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class OrderController {

    @Autowired
    private OrderService orderService;

    private String getUserId() {
        return (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @PostMapping("/customer/orders")
    public ResponseEntity<?> placeOrder(@RequestBody Map<String, Object> request) {
        try {
            String customerId = getUserId();
            Integer restaurantId = (Integer) request.get("restaurant_id");
            String address = (String) request.get("address");
            String pincode = (String) request.get("pincode");
            if (pincode == null || pincode.trim().isEmpty()) {
                pincode = "000000"; // Fallback if missing
            }
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = (List<Map<String, Object>>) request.get("items");

            Integer orderId = orderService.placeOrder(customerId, restaurantId, address, pincode, items);

            return ResponseEntity.ok(Map.of("msg", "Order placed successfully", "order_id", orderId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("msg", e.getMessage()));
        }
    }

    @GetMapping("/partner/kitchen-orders")
    public ResponseEntity<?> getKitchenOrders() {
        try {
            Integer restaurantId = Integer.parseInt(getUserId());
            List<Map<String, Object>> rows = orderService.getKitchenOrders(restaurantId);
            return ResponseEntity.ok(rows);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("msg", e.getMessage()));
        }
    }

    @GetMapping("/customer/orders/my")
    public ResponseEntity<?> getMyOrders() {
        try {
            String customerId = getUserId();
            List<Map<String, Object>> orders = orderService.getCustomerOrders(customerId);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("msg", e.getMessage()));
        }
    }

    @GetMapping("/customer/orders/{orderId}")
    public ResponseEntity<?> getOrderById(@PathVariable Integer orderId) {
        try {
            String customerId = getUserId();
            List<Map<String, Object>> orders = orderService.getCustomerOrders(customerId);
            for (Map<String, Object> order : orders) {
                if (order.get("order_id").equals(orderId)) {
                    return ResponseEntity.ok(order);
                }
            }
            return ResponseEntity.status(404).body(Map.of("msg", "Order not found"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("msg", e.getMessage()));
        }
    }

    @PutMapping("/partner/update-order-status")
    public ResponseEntity<?> updateOrderStatus(@RequestBody Map<String, Object> request) {
        try {
            Integer orderId = (Integer) request.get("orderId");
            String status = (String) request.get("status");
            Integer restaurantId = Integer.parseInt(getUserId());

            orderService.updateOrderStatusSecure(orderId, status, restaurantId);

            return ResponseEntity.ok(Map.of("msg", "Order status updated"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("msg", e.getMessage(), "cause", String.valueOf(e.getCause())));
        }
    }

    @GetMapping("/debug-update")
    public ResponseEntity<?> debugUpdate() {
        try {
            orderService.updateOrderStatusSecure(40, "Ready", 24);
            return ResponseEntity.ok("Success!");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("msg", "Error: " + e.getMessage(), "cause", String.valueOf(e.getCause())));
        }
    }

}
