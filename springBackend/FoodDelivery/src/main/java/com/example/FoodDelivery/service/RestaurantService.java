package com.example.FoodDelivery.service;

import com.example.FoodDelivery.dto.RestaurantDTO;
import com.example.FoodDelivery.dto.SearchSuggestionDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Service
public class RestaurantService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<RestaurantDTO> getNearbyRestaurants(double lat, double lng, int page, int size) {
        String query = "SELECT " +
                "  r.restaurant_id, " +
                "  r.restaurant_id AS location_id, " +
                "  r.restaurant_name, " +
                "  r.cuisine_type, " +
                "  r.image_url, " +
                "  COALESCE(r.city, '') AS city, " +
                "  COALESCE(r.street_address, '') AS street_address, " +
                "  COALESCE(r.pincode, '') AS pincode, " +
                "  (earth_distance(ll_to_earth(?, ?), ll_to_earth(r.lat, r.long)) / 1000.0) AS distance_in_km " +
                "FROM restaurant r " +
                "WHERE " +
                "  r.lat IS NOT NULL AND r.long IS NOT NULL AND " +
                "  r.is_accepting_orders = true AND " +
                "  (r.opening_time IS NOT NULL AND r.closing_time IS NOT NULL) AND " +
                "  CURRENT_TIME BETWEEN r.opening_time::time AND r.closing_time::time AND " +
                "  earth_box(ll_to_earth(?, ?), 20000) @> ll_to_earth(r.lat, r.long) AND " +
                "  earth_distance(ll_to_earth(?, ?), ll_to_earth(r.lat, r.long)) <= 20000 " +
                "ORDER BY distance_in_km ASC " +
                "LIMIT ? OFFSET ?";
        int offset = (page - 1) * size;

        return jdbcTemplate.query(query, new RowMapper<RestaurantDTO>() {
            @Override
            public RestaurantDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                RestaurantDTO dto = new RestaurantDTO();
                dto.setId(rs.getLong("restaurant_id"));
                dto.setLocation_id(rs.getLong("location_id"));
                dto.setRestaurant_name(rs.getString("restaurant_name"));
                dto.setCuisine_type(rs.getString("cuisine_type"));
                dto.setImage_url(rs.getString("image_url"));
                dto.setCity(rs.getString("city"));
                dto.setStreet_address(rs.getString("street_address"));
                dto.setPincode(rs.getString("pincode"));

                double distance = rs.getDouble("distance_in_km");
                dto.setDistance_in_km(String.format("%.1f", distance));

                return dto;
            }
        }, lat, lng, lat, lng, lat, lng, size, offset);
    }

    public List<SearchSuggestionDTO> searchNearbyRestaurants(double lat, double lng, String keyword) {
        String query = "SELECT " +
                "  r.restaurant_id, " +
                "  r.restaurant_name, " +
                "  (earth_distance(ll_to_earth(?, ?), ll_to_earth(r.lat, r.long)) / 1000.0) AS distance_in_km " +
                "FROM restaurant r " +
                "WHERE " +
                "  r.lat IS NOT NULL AND r.long IS NOT NULL AND " +
                "  r.is_accepting_orders = true AND " +
                "  (r.opening_time IS NOT NULL AND r.closing_time IS NOT NULL) AND " +
                "  CURRENT_TIME BETWEEN r.opening_time::time AND r.closing_time::time AND " +
                "  earth_box(ll_to_earth(?, ?), 20000) @> ll_to_earth(r.lat, r.long) AND " +
                "  earth_distance(ll_to_earth(?, ?), ll_to_earth(r.lat, r.long)) <= 20000 AND " +
                "  r.restaurant_name ILIKE ? " +
                "ORDER BY distance_in_km ASC " +
                "LIMIT 10";

        String searchParam = keyword + "%";

        return jdbcTemplate.query(query, new RowMapper<SearchSuggestionDTO>() {
            @Override
            public SearchSuggestionDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                SearchSuggestionDTO dto = new SearchSuggestionDTO();
                dto.setId(rs.getLong("restaurant_id"));
                dto.setRestaurant_name(rs.getString("restaurant_name"));

                double distance = rs.getDouble("distance_in_km");
                dto.setDistance_in_km(String.format("%.1f", distance));

                return dto;
            }
        }, lat, lng, lat, lng, lat, lng, searchParam);
    }

    public com.example.FoodDelivery.dto.RestaurantMenuResponseDTO getRestaurantMenu(Long restaurantId) {
        String restaurantQuery = "SELECT r.restaurant_name, r.image_url, r.street_address, r.city " +
                "FROM restaurant r " +
                "WHERE r.restaurant_id = ? LIMIT 1";

        List<java.util.Map<String, Object>> restaurantResults = jdbcTemplate.queryForList(restaurantQuery,
                restaurantId);
        if (restaurantResults.isEmpty()) {
            throw new RuntimeException("Restaurant not found");
        }

        com.example.FoodDelivery.dto.RestaurantMenuResponseDTO.RestaurantInfo info = new com.example.FoodDelivery.dto.RestaurantMenuResponseDTO.RestaurantInfo();
        info.setName((String) restaurantResults.get(0).get("restaurant_name"));
        info.setStreet_address((String) restaurantResults.get(0).get("street_address"));
        info.setCity((String) restaurantResults.get(0).get("city"));
        info.setImage_url((String) restaurantResults.get(0).get("image_url"));

        String menuQuery = "SELECT item_id, item_name, description, price, image_url FROM item WHERE restaurant_id = ? AND in_stock = true";

        List<com.example.FoodDelivery.dto.RestaurantMenuResponseDTO.MenuItemDTO> menu = jdbcTemplate.query(menuQuery,
                new RowMapper<com.example.FoodDelivery.dto.RestaurantMenuResponseDTO.MenuItemDTO>() {
                    @Override
                    public com.example.FoodDelivery.dto.RestaurantMenuResponseDTO.MenuItemDTO mapRow(ResultSet rs,
                            int rowNum) throws SQLException {
                        com.example.FoodDelivery.dto.RestaurantMenuResponseDTO.MenuItemDTO item = new com.example.FoodDelivery.dto.RestaurantMenuResponseDTO.MenuItemDTO();
                        item.setItem_id(rs.getLong("item_id"));
                        item.setItem_name(rs.getString("item_name"));
                        item.setDescription(rs.getString("description"));
                        item.setPrice(rs.getBigDecimal("price"));
                        item.setImage_url(rs.getString("image_url"));
                        return item;
                    }
                }, restaurantId);

        com.example.FoodDelivery.dto.RestaurantMenuResponseDTO response = new com.example.FoodDelivery.dto.RestaurantMenuResponseDTO();
        response.setRestaurant(info);
        response.setMenu(menu);

        return response;
    }
}
