package com.example.FoodDelivery.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class AssignmentScheduler {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private AssignmentService assignmentService;

    @Scheduled(fixedRate = 15000)
    public void checkTimeouts() {
        try {
            List<Map<String, Object>> timedOutOrders = jdbcTemplate.queryForList(
                "SELECT order_id, delivery_id FROM orders " +
                "WHERE order_status = 'Assigned' " +
                "AND assigned_at IS NOT NULL " +
                "AND assigned_at < NOW() - INTERVAL '90 seconds'"
            );

            for (Map<String, Object> order : timedOutOrders) {
                Integer orderId = (Integer) order.get("order_id");
                Integer deliveryId = (Integer) order.get("delivery_id");

                if (orderId != null && deliveryId != null) {
                    try {
                        System.out.println("Assignment timeout for order #" + orderId +
                                " (rider " + deliveryId + "). Cascading to next rider...");
                        assignmentService.handleRejection(orderId, deliveryId);
                    } catch (Exception innerEx) {
                        System.err.println("Error cascading order #" + orderId + ": " + innerEx.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("AssignmentScheduler error: " + e.getMessage());
        }
    }
}
