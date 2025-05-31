package com.example.FoodDelivery.dto;

public class RecommendationDTO {
    private Long item_id;
    private String item_name;
    private Long restaurant_id;
    private String restaurant_name;
    private Double similarity_score;

    public RecommendationDTO() {}

    public RecommendationDTO(Long item_id, String item_name, Long restaurant_id, String restaurant_name, Double similarity_score) {
        this.item_id = item_id;
        this.item_name = item_name;
        this.restaurant_id = restaurant_id;
        this.restaurant_name = restaurant_name;
        this.similarity_score = similarity_score;
    }

    public Long getItem_id() { return item_id; }
    public void setItem_id(Long item_id) { this.item_id = item_id; }

    public String getItem_name() { return item_name; }
    public void setItem_name(String item_name) { this.item_name = item_name; }

    public Long getRestaurant_id() { return restaurant_id; }
    public void setRestaurant_id(Long restaurant_id) { this.restaurant_id = restaurant_id; }

    public String getRestaurant_name() { return restaurant_name; }
    public void setRestaurant_name(String restaurant_name) { this.restaurant_name = restaurant_name; }

    public Double getSimilarity_score() { return similarity_score; }
    public void setSimilarity_score(Double similarity_score) { this.similarity_score = similarity_score; }
}
