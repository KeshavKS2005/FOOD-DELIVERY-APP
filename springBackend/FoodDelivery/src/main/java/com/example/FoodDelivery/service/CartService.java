package com.example.FoodDelivery.service;

import com.example.FoodDelivery.dto.CartItemResponseDTO;
import com.example.FoodDelivery.dto.CartResponseDTO;
import com.example.FoodDelivery.repository.CartRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Transactional
    public void addItemToCart(String customerIdStr, Long itemId, int quantity, Double lat, Double lng) {
        UUID customerId = UUID.fromString(customerIdStr);

        List<Map<String, Object>> itemResult = cartRepository.getItemDetails(itemId);

        if (itemResult.isEmpty()) {
            throw new RuntimeException("Item not found.");
        }

        Long restaurantId = ((Number) itemResult.get(0).get("restaurant_id")).longValue();
        BigDecimal priceAtAddition = (BigDecimal) itemResult.get(0).get("price");

        List<Map<String, Object>> locationCheckResult = cartRepository.checkDeliveryZone(restaurantId, lat, lng);

        if (locationCheckResult.isEmpty()) {
            throw new RuntimeException("Sorry, this restaurant is too far (over 10km) or does not have a valid location.");
        }
        List<Map<String, Object>> cartResult = cartRepository.getCartByCustomer(customerId);

        Long cartId;

        if (!cartResult.isEmpty()) {
            cartId = ((Number) cartResult.get(0).get("cart_id")).longValue();
            Long existingRestaurantId = ((Number) cartResult.get(0).get("restaurant_id")).longValue();

            if (!existingRestaurantId.equals(restaurantId)) {
                throw new RuntimeException("Cannot add items from multiple restaurants. Please clear your current cart first.");
            }

            cartRepository.updateCartTimestamp(cartId);
        } else {
            cartId = cartRepository.createCart(customerId, restaurantId);
        }

        List<Map<String, Object>> cartItemResult = cartRepository.getCartItem(cartId, itemId);

        if (!cartItemResult.isEmpty()) {
            Long cartItemId = ((Number) cartItemResult.get(0).get("cart_item_id")).longValue();
            cartRepository.incrementCartItemQuantity(cartItemId, quantity);
        } else {
            cartRepository.insertCartItem(cartId, itemId, quantity, priceAtAddition);
        }
    }

    public CartResponseDTO getCartDetails(String customerIdStr) {
        UUID customerId = UUID.fromString(customerIdStr);

        List<Map<String, Object>> rows = cartRepository.getCartDetails(customerId);

        if (rows.isEmpty()) {
            return null; // Return null to indicate empty cart
        }

        CartResponseDTO dto = new CartResponseDTO();
        dto.setCart_id(((Number) rows.get(0).get("cart_id")).longValue());
        dto.setRestaurant_id(((Number) rows.get(0).get("restaurant_id")).longValue());
        dto.setRestaurant_name((String) rows.get(0).get("restaurant_name"));

        List<CartItemResponseDTO> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            CartItemResponseDTO item = new CartItemResponseDTO();
            item.setItem_id(((Number) row.get("item_id")).longValue());
            item.setItem_name((String) row.get("item_name"));
            item.setImage_url((String) row.get("image_url"));
            item.setQuantity(((Number) row.get("quantity")).intValue());
            item.setPrice((BigDecimal) row.get("price"));
            items.add(item);
        }
        dto.setItems(items);

        return dto;
    }

    @Transactional
    public void updateCartItemQuantity(String customerIdStr, Long itemId, int quantity) {
        UUID customerId = UUID.fromString(customerIdStr);

        List<Map<String, Object>> cartResult = cartRepository.getCartByCustomer(customerId);
        if (cartResult.isEmpty()) {
            throw new RuntimeException("Active cart not found.");
        }
        Long cartId = ((Number) cartResult.get(0).get("cart_id")).longValue();

        int rowsAffected = cartRepository.updateCartItemQuantity(cartId, itemId, quantity);
        if (rowsAffected == 0) {
            throw new RuntimeException("Item not found in cart.");
        }

        cartRepository.updateCartTimestamp(cartId);
    }

    @Transactional
    public void removeCartItem(String customerIdStr, Long itemId) {
        UUID customerId = UUID.fromString(customerIdStr);

        List<Map<String, Object>> cartResult = cartRepository.getCartByCustomer(customerId);
        if (cartResult.isEmpty()) {
            throw new RuntimeException("Active cart not found.");
        }
        Long cartId = ((Number) cartResult.get(0).get("cart_id")).longValue();

        int rowsAffected = cartRepository.deleteCartItem(cartId, itemId);
        if (rowsAffected == 0) {
            throw new RuntimeException("Item not found in cart.");
        }

        Integer count = cartRepository.countCartItems(cartId);
        if (count == null || count == 0) {
            cartRepository.deleteCartById(cartId);
        } else {
            cartRepository.updateCartTimestamp(cartId);
        }
    }

    @Transactional
    public void clearCustomerCart(String customerIdStr) {
        UUID customerId = UUID.fromString(customerIdStr);

        int rowsAffected = cartRepository.deleteCartByCustomer(customerId);
        if (rowsAffected == 0) {
            throw new RuntimeException("No active cart found to clear.");
        }
    }
}
