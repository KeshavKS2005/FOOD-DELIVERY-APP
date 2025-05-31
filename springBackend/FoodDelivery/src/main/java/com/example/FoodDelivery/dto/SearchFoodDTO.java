package com.example.FoodDelivery.dto;

public class SearchFoodDTO {
    private Long item_id;
    private String item_name;
    private Long restaurant_id;
    private String restaurant_name;
    private String distance_in_km;

    public SearchFoodDTO() {}

    public SearchFoodDTO(Long item_id, String item_name, Long restaurant_id, String restaurant_name, String distance_in_km) {
        this.item_id = item_id;
        this.item_name = item_name;
        this.restaurant_id = restaurant_id;
        this.restaurant_name = restaurant_name;
        this.distance_in_km = distance_in_km;
    }

    public Long getItem_id() { return item_id; }
    public void setItem_id(Long item_id) { this.item_id = item_id; }

    public String getItem_name() { return item_name; }
    public void setItem_name(String item_name) { this.item_name = item_name; }

    public Long getRestaurant_id() { return restaurant_id; }
    public void setRestaurant_id(Long restaurant_id) { this.restaurant_id = restaurant_id; }

    public String getRestaurant_name() { return restaurant_name; }
    public void setRestaurant_name(String restaurant_name) { this.restaurant_name = restaurant_name; }

    public String getDistance_in_km() { return distance_in_km; }
    public void setDistance_in_km(String distance_in_km) { this.distance_in_km = distance_in_km; }
}
