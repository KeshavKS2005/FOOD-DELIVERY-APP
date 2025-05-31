package com.example.FoodDelivery.dto;

import java.util.List;

public class CartResponseDTO {
    private Long cart_id;
    private Long restaurant_id;
    private String restaurant_name;
    private List<CartItemResponseDTO> items;

    public Long getCart_id() { return cart_id; }
    public void setCart_id(Long cart_id) { this.cart_id = cart_id; }
    public Long getRestaurant_id() { return restaurant_id; }
    public void setRestaurant_id(Long restaurant_id) { this.restaurant_id = restaurant_id; }
    public String getRestaurant_name() { return restaurant_name; }
    public void setRestaurant_name(String restaurant_name) { this.restaurant_name = restaurant_name; }
    public List<CartItemResponseDTO> getItems() { return items; }
    public void setItems(List<CartItemResponseDTO> items) { this.items = items; }
}
