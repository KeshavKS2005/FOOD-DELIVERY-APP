package com.example.FoodDelivery.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.PostConstruct;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

@Service
public class AssignmentService {

    @Autowired
    private JdbcTemplate jdbcTemplate;


    @Transactional
    public void assignOrder(Integer orderId) {
        List<Map<String, Object>> orderRows = jdbcTemplate.queryForList(
            "SELECT restaurant_id, order_status FROM orders WHERE order_id = ?", orderId
        );
        if (orderRows.isEmpty()) return;

        String currentStatus = (String) orderRows.get(0).get("order_status");
        if (!"Ready".equals(currentStatus)) return;

        Integer restaurantId = (Integer) orderRows.get(0).get("restaurant_id");

        List<Map<String, Object>> restRows = jdbcTemplate.queryForList(
            "SELECT lat, long FROM restaurant WHERE restaurant_id = ?", restaurantId
        );
        if (restRows.isEmpty()) return;

        Double restLat = restRows.get(0).get("lat") != null
                ? ((Number) restRows.get(0).get("lat")).doubleValue() : null;
        Double restLng = restRows.get(0).get("long") != null
                ? ((Number) restRows.get(0).get("long")).doubleValue() : null;

        Integer riderId = findBestRiderViaML(orderId, restLat, restLng);

        if (riderId == null) {
            jdbcTemplate.update("DELETE FROM order_rider_rejections WHERE order_id = ?", orderId);
            riderId = findBestRiderViaML(orderId, restLat, restLng);
        }

        if (riderId == null) return;

        jdbcTemplate.update(
            "UPDATE orders SET delivery_id = ?, order_status = 'Assigned', assigned_at = NOW() WHERE order_id = ?",
            riderId, orderId
        );
    }

    private Integer findBestRiderViaML(Integer orderId, Double restLat, Double restLng) {
        List<Map<String, Object>> riders;
        
        String sql;
        if (restLat != null && restLng != null) {
            sql = "SELECT dp.delivery_id, dp.deliveries_today, " +
                  "COALESCE(dp.acceptance_rate, 0.8) as acceptance_rate, " +
                  "COALESCE(dp.speed_score, 0.8) as speed_score, " +
                  "(6371 * acos(LEAST(1.0, " +
                  "  cos(radians(?)) * cos(radians(dp.lat)) * cos(radians(dp.long) - radians(?)) + " +
                  "  sin(radians(?)) * sin(radians(dp.lat))" +
                  "))) AS distance " +
                  "FROM delivery_partner dp " +
                  "WHERE dp.is_available = TRUE AND dp.lat IS NOT NULL AND dp.long IS NOT NULL " +
                  "AND dp.delivery_id NOT IN (" +
                  "  SELECT orr.delivery_id FROM order_rider_rejections orr WHERE orr.order_id = ?" +
                  ")";
            riders = jdbcTemplate.queryForList(sql, restLat, restLng, restLat, orderId);
        } else {
            sql = "SELECT dp.delivery_id, dp.deliveries_today, " +
                  "COALESCE(dp.acceptance_rate, 0.8) as acceptance_rate, " +
                  "COALESCE(dp.speed_score, 0.8) as speed_score, " +
                  "0.0 AS distance " +
                  "FROM delivery_partner dp " +
                  "WHERE dp.is_available = TRUE " +
                  "AND dp.delivery_id NOT IN (" +
                  "  SELECT orr.delivery_id FROM order_rider_rejections orr WHERE orr.order_id = ?" +
                  ")";
            riders = jdbcTemplate.queryForList(sql, orderId);
        }

        if (riders.isEmpty()) return null;

        List<Map<String, Object>> candidates = new ArrayList<>();
        double maxDist = 0;
        int maxDeliveries = 0;

        for (Map<String, Object> r : riders) {
            double dist = r.get("distance") != null ? ((Number) r.get("distance")).doubleValue() : 0.0;
            int deliveries = r.get("deliveries_today") != null ? ((Number) r.get("deliveries_today")).intValue() : 0;
            if (dist > maxDist) maxDist = dist;
            if (deliveries > maxDeliveries) maxDeliveries = deliveries;
        }

        for (Map<String, Object> r : riders) {
            double dist = r.get("distance") != null ? ((Number) r.get("distance")).doubleValue() : 0.0;
            int deliveries = r.get("deliveries_today") != null ? ((Number) r.get("deliveries_today")).intValue() : 0;
            
            double proximityScore = maxDist == 0 ? 1.0 : Math.max(0.0, 1.0 - (dist / maxDist));
            
            double freshnessScore = maxDeliveries == 0 ? 1.0 : Math.max(0.0, 1.0 - ((double) deliveries / maxDeliveries));

            Map<String, Object> candidate = new HashMap<>();
            candidate.put("delivery_id", r.get("delivery_id"));
            candidate.put("proximity_score", proximityScore);
            candidate.put("acceptance_rate", r.get("acceptance_rate"));
            candidate.put("speed_score", r.get("speed_score"));
            candidate.put("freshness_score", freshnessScore);
            candidates.add(candidate);
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("order_id", orderId);
        payload.put("candidates", candidates);

        try {
            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

            System.out.println("\n========== ML SERVICE CALL START ==========");
            System.out.println("Target: POST http://localhost:8000/score-riders");
            System.out.println("ML Input Payload: " + payload);

            ResponseEntity<Map> response = restTemplate.postForEntity("http://localhost:8000/score-riders", request, Map.class);
            
            System.out.println("ML Service HTTP Status: " + response.getStatusCode());
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> body = response.getBody();
                
                System.out.println("ML Output Response: " + body);
                System.out.println("========== ML SERVICE CALL END ==========\n");

                if (body.containsKey("best_delivery_id")) {
                    Integer bestId = ((Number) body.get("best_delivery_id")).intValue();
                    System.out.println("=> RESULT: ML Service successfully assigned Order #" + orderId + " to Rider #" + bestId);
                    return bestId;
                }
            }
        } catch (Exception e) {
            System.err.println("ML Service call failed, falling back to closest rider. Error: " + e.getMessage());
            
            Integer closestId = null;
            double minDist = Double.MAX_VALUE;
            for (Map<String, Object> r : riders) {
                double d = r.get("distance") != null ? ((Number) r.get("distance")).doubleValue() : 0.0;
                if (d < minDist) {
                    minDist = d;
                    closestId = (Integer) r.get("delivery_id");
                }
            }
            return closestId != null ? closestId : (Integer) riders.get(0).get("delivery_id");
        }

        Integer defaultId = null;
        double minDist = Double.MAX_VALUE;
        for (Map<String, Object> r : riders) {
            double d = r.get("distance") != null ? ((Number) r.get("distance")).doubleValue() : 0.0;
            if (d < minDist) {
                minDist = d;
                defaultId = (Integer) r.get("delivery_id");
            }
        }
        return defaultId != null ? defaultId : (Integer) riders.get(0).get("delivery_id");
    }

    @Transactional
    public void handleRejection(Integer orderId, Integer deliveryId) {
        try {
            jdbcTemplate.update(
                "INSERT INTO order_rider_rejections (order_id, delivery_id) VALUES (?, ?) ON CONFLICT DO NOTHING",
                orderId, deliveryId
            );
        } catch (Exception e) {
        }

        jdbcTemplate.update(
            "UPDATE orders SET delivery_id = NULL, order_status = 'Ready', assigned_at = NULL WHERE order_id = ?",
            orderId
        );

        assignOrder(orderId);
    }
}
