package com.example.FoodDelivery.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class CartRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Map<String, Object>> getItemDetails(Long itemId) {
        return jdbcTemplate.queryForList(
                "SELECT restaurant_id, price FROM item WHERE item_id = ?", itemId);
    }

    public List<Map<String, Object>> checkDeliveryZone(Long restaurantId, Double lat, Double lng) {
        String query = "SELECT r.restaurant_id " +
                "FROM restaurant r " +
                "WHERE r.restaurant_id = ? " +
                "AND r.lat IS NOT NULL AND r.long IS NOT NULL " +
                "AND earth_box(ll_to_earth(?, ?), 10000) @> ll_to_earth(r.lat, r.long) " +
                "AND earth_distance(ll_to_earth(?, ?), ll_to_earth(r.lat, r.long)) <= 10000 " +
                "LIMIT 1";
        return jdbcTemplate.queryForList(query, restaurantId, lat, lng, lat, lng);
    }

    public List<Map<String, Object>> getCartByCustomer(UUID customerId) {
        return jdbcTemplate.queryForList(
                "SELECT cart_id, restaurant_id FROM cart WHERE customer_id = ?", customerId);
    }

    public void updateCartTimestamp(Long cartId) {
        jdbcTemplate.update("UPDATE cart SET updated_at = NOW() WHERE cart_id = ?", cartId);
    }

    public Long createCart(UUID customerId, Long restaurantId) {
        return jdbcTemplate.queryForObject(
                "INSERT INTO cart (customer_id, restaurant_id) VALUES (?, ?) RETURNING cart_id",
                Long.class, customerId, restaurantId);
    }

    public List<Map<String, Object>> getCartItem(Long cartId, Long itemId) {
        return jdbcTemplate.queryForList(
                "SELECT cart_item_id, quantity FROM cart_items WHERE cart_id = ? AND item_id = ?", cartId, itemId);
    }

    public void incrementCartItemQuantity(Long cartItemId, int quantity) {
        jdbcTemplate.update("UPDATE cart_items SET quantity = quantity + ? WHERE cart_item_id = ?", quantity, cartItemId);
    }

    public void insertCartItem(Long cartId, Long itemId, int quantity, BigDecimal priceAtAddition) {
        jdbcTemplate.update("INSERT INTO cart_items (cart_id, item_id, quantity, price_at_addition) VALUES (?, ?, ?, ?)",
                cartId, itemId, quantity, priceAtAddition);
    }

    public List<Map<String, Object>> getCartDetails(UUID customerId) {
        String query = "SELECT c.cart_id, r.restaurant_name, c.restaurant_id, ci.item_id, i.item_name, i.image_url, ci.quantity, ci.price_at_addition AS price " +
                "FROM cart c " +
                "JOIN restaurant r ON c.restaurant_id = r.restaurant_id " +
                "JOIN cart_items ci ON c.cart_id = ci.cart_id " +
                "JOIN item i ON ci.item_id = i.item_id " +
                "WHERE c.customer_id = ?";
        return jdbcTemplate.queryForList(query, customerId);
    }

    public int updateCartItemQuantity(Long cartId, Long itemId, int quantity) {
        return jdbcTemplate.update("UPDATE cart_items SET quantity = ? WHERE cart_id = ? AND item_id = ?", quantity, cartId, itemId);
    }

    public int deleteCartItem(Long cartId, Long itemId) {
        return jdbcTemplate.update("DELETE FROM cart_items WHERE cart_id = ? AND item_id = ?", cartId, itemId);
    }

    public Integer countCartItems(Long cartId) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM cart_items WHERE cart_id = ?", Integer.class, cartId);
    }

    public void deleteCartById(Long cartId) {
        jdbcTemplate.update("DELETE FROM cart WHERE cart_id = ?", cartId);
    }

    public int deleteCartByCustomer(UUID customerId) {
        return jdbcTemplate.update("DELETE FROM cart WHERE customer_id = ?", customerId);
    }
}
