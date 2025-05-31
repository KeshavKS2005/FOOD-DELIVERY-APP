package com.example.FoodDelivery.dto;

public class SearchSuggestionDTO {
    private Long id;
    private String restaurant_name;
    private String distance_in_km;

    public SearchSuggestionDTO() {}

    public SearchSuggestionDTO(Long id, String restaurant_name, String distance_in_km) {
        this.id = id;
        this.restaurant_name = restaurant_name;
        this.distance_in_km = distance_in_km;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRestaurant_name() {
        return restaurant_name;
    }

    public void setRestaurant_name(String restaurant_name) {
        this.restaurant_name = restaurant_name;
    }

    public String getDistance_in_km() {
        return distance_in_km;
    }

    public void setDistance_in_km(String distance_in_km) {
        this.distance_in_km = distance_in_km;
    }
}
