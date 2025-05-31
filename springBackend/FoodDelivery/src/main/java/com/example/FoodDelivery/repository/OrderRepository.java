package com.example.FoodDelivery.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class OrderRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public Double getItemPrice(Integer itemId) {
        return jdbcTemplate.queryForObject("SELECT price FROM item WHERE item_id = ?", Double.class, itemId);
    }

    public Integer insertOrder(UUID customerId, Integer restaurantId, Double totalAmount, String address, String pincode) {
        String insertOrderSql = "INSERT INTO orders (customer_id, restaurant_id, order_status, total_amount, order_date, delivery_address, customer_pincode) " +
                                "VALUES (?, ?, 'Pending', ?, ?, ?, ?) RETURNING order_id";
        return jdbcTemplate.queryForObject(insertOrderSql, Integer.class, 
            customerId, restaurantId, totalAmount, new Timestamp(System.currentTimeMillis()), address, pincode);
    }

    public void insertOrderItem(Integer orderId, Integer itemId, Integer quantity) {
        String insertItemSql = "INSERT INTO order_items (order_id, item_id, quantity) VALUES (?, ?, ?)";
        jdbcTemplate.update(insertItemSql, orderId, itemId, quantity);
    }

    public List<Map<String, Object>> getKitchenOrders(Integer restaurantId) {
        String query = "SELECT o.order_id, o.order_status, o.order_date, o.delivery_address, o.customer_pincode, " +
                "i.item_name, oi.quantity " +
                "FROM orders o " +
                "JOIN order_items oi ON o.order_id = oi.order_id " +
                "JOIN item i ON oi.item_id = i.item_id " +
                "WHERE o.restaurant_id = ? " +
                "ORDER BY o.order_date DESC";
        return jdbcTemplate.queryForList(query, restaurantId);
    }

    public List<Map<String, Object>> getCustomerOrders(UUID customerId) {
        String query = "SELECT o.order_id, o.order_status, o.order_date, o.delivery_address, o.customer_pincode, o.total_amount as amount, " +
                "r.restaurant_name, p.status as payment_status, dp.name as partner_name, dp.phone as partner_phone, " +
                "i.item_name, i.price, oi.quantity " +
                "FROM orders o " +
                "JOIN restaurant r ON o.restaurant_id = r.restaurant_id " +
                "LEFT JOIN payment p ON o.payment_id = p.payment_id " +
                "LEFT JOIN delivery_partner dp ON o.delivery_id = dp.delivery_id " +
                "JOIN order_items oi ON o.order_id = oi.order_id " +
                "JOIN item i ON oi.item_id = i.item_id " +
                "WHERE o.customer_id = ? " +
                "ORDER BY o.order_date DESC";
        return jdbcTemplate.queryForList(query, customerId);
    }

    public void updateOrderStatus(Integer orderId, String status) {
        String updateSql = "UPDATE orders SET order_status = ? WHERE order_id = ?";
        jdbcTemplate.update(updateSql, status, orderId);
    }

    public int updateOrderStatusSecure(Integer orderId, String status, Integer restaurantId) {
        String updateSql = "UPDATE orders SET order_status = ? WHERE order_id = ? AND restaurant_id = ?";
        return jdbcTemplate.update(updateSql, status, orderId, restaurantId);
    }
}
