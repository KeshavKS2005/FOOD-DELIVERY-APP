package com.example.FoodDelivery.service;

import com.example.FoodDelivery.dto.RecommendationDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private double calculateSimilarityScore(
            double userSpiciness, double userSweetness, double userSavoriness,
            double itemSpiciness, double itemSweetness, double itemSavoriness) {

        double sumOfSquaredDiffs =
                Math.pow(userSpiciness  - itemSpiciness,  2) +
                Math.pow(userSweetness  - itemSweetness,  2) +
                Math.pow(userSavoriness - itemSavoriness, 2);

        double distance = Math.sqrt(sumOfSquaredDiffs);
        return 1.0 / (1.0 + distance);
    }

    public List<RecommendationDTO> getTasteTwinRecommendations(UUID customerId, Double lat, Double lng) {

           
        String historyQuery =
            "SELECT if2.spiciness, if2.sweetness, if2.savoriness " +
            "FROM orders o " +
            "JOIN order_items oi ON o.order_id = oi.order_id " +
            "JOIN item_features if2 ON oi.item_id = if2.item_id " +
            "WHERE o.customer_id = ? " +
            "GROUP BY if2.spiciness, if2.sweetness, if2.savoriness";

        List<Map<String, Object>> historyRows = jdbcTemplate.queryForList(historyQuery, customerId);

        if (historyRows.isEmpty()) {
            return List.of();
        }


        double userSpiciness  = historyRows.stream().mapToDouble(r -> toDouble(r.get("spiciness"))).average().orElse(0);
        double userSweetness  = historyRows.stream().mapToDouble(r -> toDouble(r.get("sweetness"))).average().orElse(0);
        double userSavoriness = historyRows.stream().mapToDouble(r -> toDouble(r.get("savoriness"))).average().orElse(0);

        String candidatesQuery =
            "SELECT DISTINCT ON (i.item_id) " +
            "  i.item_id, i.item_name, i.restaurant_id, r.restaurant_name, " +
            "  if2.spiciness, if2.sweetness, if2.savoriness " +
            "FROM item i " +
            "JOIN restaurant r ON i.restaurant_id = r.restaurant_id " +
            "JOIN item_features if2 ON i.item_id = if2.item_id " +
            "WHERE i.item_id NOT IN ( " +
            "    SELECT oi.item_id FROM orders o " +
            "    JOIN order_items oi ON o.order_id = oi.order_id " +
            "    WHERE o.customer_id = ? " +
            ") " +
            "AND r.lat IS NOT NULL AND r.long IS NOT NULL " +
            "AND earth_box(ll_to_earth(?, ?), 10000) @> ll_to_earth(r.lat, r.long) " +
            "AND earth_distance(ll_to_earth(?, ?), ll_to_earth(r.lat, r.long)) <= 10000 " +
            "LIMIT 500";

        List<Map<String, Object>> candidateRows = jdbcTemplate.queryForList(
            candidatesQuery, customerId, lat, lng, lat, lng
        );

        return candidateRows.stream()
            .map(row -> {
                double itemSpiciness  = toDouble(row.get("spiciness"));
                double itemSweetness  = toDouble(row.get("sweetness"));
                double itemSavoriness = toDouble(row.get("savoriness"));

                double score = calculateSimilarityScore(
                    userSpiciness, userSweetness, userSavoriness,
                    itemSpiciness, itemSweetness, itemSavoriness
                );

                RecommendationDTO dto = new RecommendationDTO();
                dto.setItem_id(toLong(row.get("item_id")));
                dto.setItem_name((String) row.get("item_name"));
                dto.setRestaurant_id(toLong(row.get("restaurant_id")));
                dto.setRestaurant_name((String) row.get("restaurant_name"));
                dto.setSimilarity_score(score);
                return dto;
            })
            .sorted(Comparator.comparingDouble(RecommendationDTO::getSimilarity_score).reversed())
            .limit(10)
            .collect(Collectors.toList());
    }

    private double toDouble(Object value) {
        if (value == null) return 0.0;
        if (value instanceof Number) return ((Number) value).doubleValue();
        try { return Double.parseDouble(value.toString()); } catch (Exception e) { return 0.0; }
    }

    private long toLong(Object value) {
        if (value == null) return 0L;
        if (value instanceof Number) return ((Number) value).longValue();
        try { return Long.parseLong(value.toString()); } catch (Exception e) { return 0L; }
    }
}
