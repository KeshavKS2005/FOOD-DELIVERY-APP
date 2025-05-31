package com.example.FoodDelivery.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class DeliveryService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Map<String, Object>> getActiveOrders(Integer deliveryId) {
        String sql = "SELECT o.order_id, o.order_status, o.total_amount as amount, o.delivery_address, " +
                     "r.restaurant_name, r.street_address as restaurant_address, " +
                     "c.customer_name, c.phone as customer_phone " +
                     "FROM orders o " +
                     "JOIN restaurant r ON o.restaurant_id = r.restaurant_id " +
                     "JOIN customer c ON o.customer_id = c.customer_id " +
                     "WHERE o.delivery_id = ? AND o.order_status IN ('Assigned', 'Accepted', 'PickedUp') " +
                     "ORDER BY o.order_date DESC";
                     
        List<Map<String, Object>> orders = jdbcTemplate.queryForList(sql, deliveryId);

        for (Map<String, Object> order : orders) {
            Integer orderId = (Integer) order.get("order_id");
            String itemsSql = "SELECT oi.quantity, i.item_name " +
                              "FROM order_items oi " +
                              "JOIN item i ON oi.item_id = i.item_id " +
                              "WHERE oi.order_id = ?";
            List<Map<String, Object>> items = jdbcTemplate.queryForList(itemsSql, orderId);
            order.put("items", items);
        }
        
        return orders;
    }

    @Transactional
    public void updateOrderStatus(Integer orderId, Integer deliveryId, String status) throws Exception {
        List<Map<String, Object>> existing = jdbcTemplate.queryForList(
            "SELECT 1 FROM orders WHERE order_id = ? AND delivery_id = ?", orderId, deliveryId
        );
        if (existing.isEmpty()) {
            throw new Exception("Order not found or not assigned to you");
        }
        
        jdbcTemplate.update("UPDATE orders SET order_status = ? WHERE order_id = ?", status, orderId);
        
        // If order is delivered, automatically increment deliveries_today for ML Tracking
        if ("Delivered".equalsIgnoreCase(status)) {
            jdbcTemplate.update(
                "UPDATE delivery_partner SET deliveries_today = COALESCE(deliveries_today, 0) + 1 WHERE delivery_id = ?", 
                deliveryId
            );
        }
    }

    public void verifyOrderAssignment(Integer orderId, Integer deliveryId) throws Exception {
        List<Map<String, Object>> existing = jdbcTemplate.queryForList(
            "SELECT 1 FROM orders WHERE order_id = ? AND delivery_id = ? AND order_status = 'Assigned'",
            orderId, deliveryId
        );
        if (existing.isEmpty()) {
            throw new Exception("Order not found or not assigned to you");
        }
    }

    public void updateLocation(Integer deliveryId, Double lat, Double lng) {
        jdbcTemplate.update(
            "UPDATE delivery_partner SET lat = ?, long = ? WHERE delivery_id = ?",
            lat, lng, deliveryId
        );
    }

    public void toggleAvailability(Integer deliveryId, Boolean isAvailable) {
        jdbcTemplate.update(
            "UPDATE delivery_partner SET is_available = ? WHERE delivery_id = ?",
            isAvailable, deliveryId
        );
    }
}
