package com.example.FoodDelivery.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class PartnerDashboardService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public Map<String, Object> getDashboardData(Long restaurantId) {
        List<Map<String, Object>> restaurantList = jdbcTemplate.queryForList(
                "SELECT restaurant_name, is_accepting_orders FROM restaurant WHERE restaurant_id = ?",
                restaurantId);

        if (restaurantList.isEmpty()) {
            throw new RuntimeException("Restaurant not found");
        }

        Map<String, Object> restaurant = restaurantList.get(0);
        String name = (String) restaurant.get("restaurant_name");
        Boolean isAcceptingOrders = (Boolean) restaurant.get("is_accepting_orders");

        List<Map<String, Object>> ordersList = jdbcTemplate.queryForList(
                "SELECT COUNT(*) AS total_orders FROM orders WHERE restaurant_id = ? AND order_date::date = CURRENT_DATE",
                restaurantId);
        Long totalOrders = ((Number) ordersList.get(0).get("total_orders")).longValue();

        List<Map<String, Object>> revenueList = jdbcTemplate.queryForList(
                "SELECT COALESCE(SUM(total_amount), 0) AS total_revenue FROM orders WHERE restaurant_id = ? AND order_date::date = CURRENT_DATE AND order_status = 'Delivered'",
                restaurantId);
        BigDecimal totalRevenue = (BigDecimal) revenueList.get(0).get("total_revenue");

        return Map.of(
                "restaurant_name", name,
                "isAcceptingOrders", isAcceptingOrders != null ? isAcceptingOrders : false,
                "today_stats", Map.of(
                        "orders", totalOrders,
                        "revenue", totalRevenue
                )
        );
    }

    @Transactional
    public boolean toggleStatus(Long restaurantId) {
        Boolean currentStatus = jdbcTemplate.queryForObject(
                "SELECT is_accepting_orders FROM restaurant WHERE restaurant_id = ?",
                Boolean.class, restaurantId);

        if (currentStatus == null) {
            currentStatus = false;
        }

        boolean newStatus = !currentStatus;

        jdbcTemplate.update(
                "UPDATE restaurant SET is_accepting_orders = ? WHERE restaurant_id = ?",
                newStatus, restaurantId);

        return newStatus;
    }
}
