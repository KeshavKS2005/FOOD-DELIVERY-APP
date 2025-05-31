package com.example.FoodDelivery.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PartnerMenuService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private CloudinaryService cloudinaryService;

    private Map<String, Object> mapItemRow(Map<String, Object> row) {
        return Map.of(
                "id", row.get("item_id"),
                "name", row.get("item_name"),
                "price", row.get("price"),
                "description", row.get("description") != null ? row.get("description") : "",
                "category", row.get("category") != null ? row.get("category") : "",
                "inStock", row.get("in_stock"),
                "image", row.get("image_url") != null ? row.get("image_url") : ""
        );
    }

    public List<Map<String, Object>> getMenuItems(Long restaurantId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT * FROM item WHERE restaurant_id = ? ORDER BY item_id ASC", restaurantId);
        return rows.stream().map(this::mapItemRow).collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> createMenuItem(Long restaurantId, String name, String description, String category, Double price, MultipartFile image) throws Exception {
        String imageUrl = null;
        if (image != null && !image.isEmpty()) {
            imageUrl = cloudinaryService.uploadImage(image, "food_items");
        }

        Long itemId = jdbcTemplate.queryForObject(
                "INSERT INTO item (restaurant_id, item_name, description, category, price, in_stock, image_url) VALUES (?, ?, ?, ?, ?, TRUE, ?) RETURNING item_id",
                Long.class, restaurantId, name, description, category, price, imageUrl);

        return getItemById(restaurantId, itemId);
    }

    @Transactional
    public Map<String, Object> updateMenuItem(Long restaurantId, Long itemId, String name, String description, String category, Double price, MultipartFile image) throws Exception {
        String imageUrl = null;
        if (image != null && !image.isEmpty()) {
            imageUrl = cloudinaryService.uploadImage(image, "food_items");
        }

        if (imageUrl != null) {
            jdbcTemplate.update(
                    "UPDATE item SET item_name=?, description=?, category=?, price=?, image_url=? WHERE item_id=? AND restaurant_id=?",
                    name, description, category, price, imageUrl, itemId, restaurantId);
        } else {
            jdbcTemplate.update(
                    "UPDATE item SET item_name=?, description=?, category=?, price=? WHERE item_id=? AND restaurant_id=?",
                    name, description, category, price, itemId, restaurantId);
        }

        return getItemById(restaurantId, itemId);
    }

    @Transactional
    public void deleteMenuItem(Long restaurantId, Long itemId) {
        int rows = jdbcTemplate.update("DELETE FROM item WHERE item_id=? AND restaurant_id=?", itemId, restaurantId);
        if (rows == 0) throw new RuntimeException("Item not found or unauthorized");
    }

    @Transactional
    public Map<String, Object> toggleItemStock(Long restaurantId, Long itemId) {
        jdbcTemplate.update("UPDATE item SET in_stock = NOT in_stock WHERE item_id=? AND restaurant_id=?", itemId, restaurantId);
        return getItemById(restaurantId, itemId);
    }

    private Map<String, Object> getItemById(Long restaurantId, Long itemId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("SELECT * FROM item WHERE item_id=? AND restaurant_id=?", itemId, restaurantId);
        if (rows.isEmpty()) throw new RuntimeException("Item not found");
        return mapItemRow(rows.get(0));
    }

    @Transactional
    public void upsertItemFeatures(Long restaurantId, Long itemId, int spiciness, double sweetness, double acidity, double savoriness, String mainProtein, String cookingMethod) {
        List<Map<String, Object>> itemCheck = jdbcTemplate.queryForList("SELECT restaurant_id FROM item WHERE item_id=?", itemId);
        if (itemCheck.isEmpty() || ((Number) itemCheck.get(0).get("restaurant_id")).longValue() != restaurantId) {
            throw new RuntimeException("Unauthorized: Item does not belong to this restaurant.");
        }

        jdbcTemplate.update(
                "INSERT INTO item_features (item_id, spiciness, sweetness, acidity, savoriness, main_protein, cooking_method) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                "ON CONFLICT (item_id) DO UPDATE SET " +
                "spiciness = EXCLUDED.spiciness, sweetness = EXCLUDED.sweetness, acidity = EXCLUDED.acidity, " +
                "savoriness = EXCLUDED.savoriness, main_protein = EXCLUDED.main_protein, cooking_method = EXCLUDED.cooking_method",
                itemId, spiciness, sweetness, acidity, savoriness, mainProtein, cookingMethod);
    }

    public Map<String, Object> getItemFeatures(Long restaurantId, Long itemId) {
        List<Map<String, Object>> itemCheck = jdbcTemplate.queryForList("SELECT restaurant_id FROM item WHERE item_id=?", itemId);
        if (itemCheck.isEmpty() || ((Number) itemCheck.get(0).get("restaurant_id")).longValue() != restaurantId) {
            throw new RuntimeException("Unauthorized: Item access denied.");
        }

        List<Map<String, Object>> result = jdbcTemplate.queryForList(
                "SELECT spiciness, sweetness, acidity, savoriness, main_protein, cooking_method FROM item_features WHERE item_id=?", itemId);

        if (result.isEmpty()) {
            return Map.of(
                    "spiciness", 1, "sweetness", 0.0, "acidity", 0.0, "savoriness", 0.0,
                    "main_protein", "", "cooking_method", ""
            );
        }
        return result.get(0);
    }
}
