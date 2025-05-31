package com.example.FoodDelivery.dto;

public class FoodItemDTO {
    private Long id;
    private Long restaurant_id;
    private String item_name;
    private String image_url;

    public FoodItemDTO() {}

    public FoodItemDTO(Long id, Long restaurant_id, String item_name, String image_url) {
        this.id = id;
        this.restaurant_id = restaurant_id;
        this.item_name = item_name;
        this.image_url = image_url;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getRestaurant_id() { return restaurant_id; }
    public void setRestaurant_id(Long restaurant_id) { this.restaurant_id = restaurant_id; }

    public String getItem_name() { return item_name; }
    public void setItem_name(String item_name) { this.item_name = item_name; }

    public String getImage_url() { return image_url; }
    public void setImage_url(String image_url) { this.image_url = image_url; }
}
