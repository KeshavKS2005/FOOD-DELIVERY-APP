package com.example.FoodDelivery.service;

import com.example.FoodDelivery.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private AssignmentService assignmentService;

    @Transactional
    public Integer placeOrder(String customerIdStr, Integer restaurantId, String address, String pincode, List<Map<String, Object>> items) {
        UUID customerId = UUID.fromString(customerIdStr);
        double totalAmount = 0;

        for (Map<String, Object> item : items) {
            Integer itemId = (Integer) item.get("item_id");
            Integer quantity = (Integer) item.get("quantity");
            Double price = orderRepository.getItemPrice(itemId);
            if (price != null) {
                totalAmount += (price * quantity);
            }
        }

        Integer orderId = orderRepository.insertOrder(customerId, restaurantId, totalAmount, address, pincode);

        for (Map<String, Object> item : items) {
            Integer itemId = (Integer) item.get("item_id");
            Integer quantity = (Integer) item.get("quantity");
            orderRepository.insertOrderItem(orderId, itemId, quantity);
        }

        return orderId;
    }

    public List<Map<String, Object>> getKitchenOrders(Integer restaurantId) {
        return orderRepository.getKitchenOrders(restaurantId);
    }

    public List<Map<String, Object>> getCustomerOrders(String customerIdStr) {
        UUID customerId = UUID.fromString(customerIdStr);
        List<Map<String, Object>> rows = orderRepository.getCustomerOrders(customerId);

        Map<Integer, Map<String, Object>> groupedOrders = new java.util.LinkedHashMap<>();

        for (Map<String, Object> row : rows) {
            Integer orderId = (Integer) row.get("order_id");

            Map<String, Object> order = groupedOrders.get(orderId);
            if (order == null) {
                order = new java.util.HashMap<>();
                order.put("order_id", orderId);
                order.put("order_status", row.get("order_status"));
                order.put("order_date", row.get("order_date"));
                order.put("delivery_address", row.get("delivery_address"));
                order.put("customer_pincode", row.get("customer_pincode"));
                order.put("amount", row.get("amount"));
                order.put("restaurant_name", row.get("restaurant_name"));
                order.put("payment_status", row.get("payment_status") != null ? row.get("payment_status") : "Pending");
                order.put("partner_name", row.get("partner_name"));
                order.put("partner_phone", row.get("partner_phone"));
                order.put("items", new java.util.ArrayList<Map<String, Object>>());

                groupedOrders.put(orderId, order);
            }

            Map<String, Object> item = new java.util.HashMap<>();
            item.put("item_name", row.get("item_name"));
            item.put("price", row.get("price"));
            item.put("quantity", row.get("quantity"));

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = (List<Map<String, Object>>) order.get("items");
            items.add(item);
        }

        return new java.util.ArrayList<>(groupedOrders.values());
    }

    @Transactional
    public void updateOrderStatus(Integer orderId, String status) {
        orderRepository.updateOrderStatus(orderId, status);
    }

    @Transactional
    public void updateOrderStatusSecure(Integer orderId, String status, Integer restaurantId) {
        int rowsAffected = orderRepository.updateOrderStatusSecure(orderId, status, restaurantId);
        if (rowsAffected == 0) {
            throw new RuntimeException("Order not found or access denied.");
        }

        if ("Ready".equals(status)) {
            try {
                assignmentService.assignOrder(orderId);
            } catch (Exception e) {
                System.err.println("Auto-assignment failed for order #" + orderId + ": " + e.getMessage());
            }
        }
    }
}
