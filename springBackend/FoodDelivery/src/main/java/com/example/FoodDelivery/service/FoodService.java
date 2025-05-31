package com.example.FoodDelivery.service;

import com.example.FoodDelivery.dto.FoodItemDTO;
import com.example.FoodDelivery.dto.SearchFoodDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Service
public class FoodService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<FoodItemDTO> getNearbyFoods(double lat, double lng, int page, int size) {
        String query = "SELECT " +
                "  i.item_id, " +
                "  i.restaurant_id, " +
                "  i.item_name, " +
                "  i.image_url, " +
                "  (earth_distance(ll_to_earth(?, ?), ll_to_earth(r.lat, r.long)) / 1000.0) AS distance_in_km " +
                "FROM item i " +
                "JOIN restaurant r ON i.restaurant_id = r.restaurant_id " +
                "WHERE " +
                "  r.lat IS NOT NULL AND r.long IS NOT NULL AND " +
                "  earth_box(ll_to_earth(?, ?), 10000) @> ll_to_earth(r.lat, r.long) AND " +
                "  earth_distance(ll_to_earth(?, ?), ll_to_earth(r.lat, r.long)) <= 10000 " +
                "ORDER BY distance_in_km ASC " +
                "LIMIT ? OFFSET ?";

        int offset = (page - 1) * size;

        return jdbcTemplate.query(query, new RowMapper<FoodItemDTO>() {
            @Override
            public FoodItemDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                FoodItemDTO dto = new FoodItemDTO();
                dto.setId(rs.getLong("item_id"));
                dto.setRestaurant_id(rs.getLong("restaurant_id"));
                dto.setItem_name(rs.getString("item_name"));

                try {
                    dto.setImage_url(rs.getString("image_url"));
                } catch (SQLException e) {
                    dto.setImage_url(null);
                }

                return dto;
            }
        }, lat, lng, lat, lng, lat, lng, size, offset);
    }

    public List<SearchFoodDTO> searchNearbyFoods(double lat, double lng, String keyword, int page, int size) {
        String query = "SELECT " +
                "  i.item_id, " +
                "  i.item_name, " +
                "  r.restaurant_id, " +
                "  r.restaurant_name, " +
                "  (earth_distance(ll_to_earth(?, ?), ll_to_earth(r.lat, r.long)) / 1000.0) AS distance_in_km " +
                "FROM item i " +
                "JOIN restaurant r ON i.restaurant_id = r.restaurant_id " +
                "WHERE " +
                "  r.lat IS NOT NULL AND r.long IS NOT NULL AND " +
                "  earth_box(ll_to_earth(?, ?), 10000) @> ll_to_earth(r.lat, r.long) AND " +
                "  earth_distance(ll_to_earth(?, ?), ll_to_earth(r.lat, r.long)) <= 10000 AND " +
                "  i.item_name ILIKE ? " +
                "ORDER BY distance_in_km ASC " +
                "LIMIT ? OFFSET ?";

        int offset = (page - 1) * size;
        String searchParam = keyword + "%";

        return jdbcTemplate.query(query, new RowMapper<SearchFoodDTO>() {
            @Override
            public SearchFoodDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                SearchFoodDTO dto = new SearchFoodDTO();
                dto.setItem_id(rs.getLong("item_id"));
                dto.setItem_name(rs.getString("item_name"));
                dto.setRestaurant_id(rs.getLong("restaurant_id"));
                dto.setRestaurant_name(rs.getString("restaurant_name"));

                double distance = rs.getDouble("distance_in_km");
                dto.setDistance_in_km(String.format("%.1f", distance));

                return dto;
            }
        }, lat, lng, lat, lng, lat, lng, searchParam, size, offset);
    }
}
