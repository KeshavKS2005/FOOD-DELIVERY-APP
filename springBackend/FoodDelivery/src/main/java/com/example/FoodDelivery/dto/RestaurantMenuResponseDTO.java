package com.example.FoodDelivery.dto;

import java.math.BigDecimal;
import java.util.List;

public class RestaurantMenuResponseDTO {
    private RestaurantInfo restaurant;
    private List<MenuItemDTO> menu;

    public RestaurantInfo getRestaurant() {
        return restaurant;
    }

    public void setRestaurant(RestaurantInfo restaurant) {
        this.restaurant = restaurant;
    }

    public List<MenuItemDTO> getMenu() {
        return menu;
    }

    public void setMenu(List<MenuItemDTO> menu) {
        this.menu = menu;
    }

    public static class RestaurantInfo {
        private String name;
        private String street_address;
        private String city;
        private String image_url;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getStreet_address() { return street_address; }
        public void setStreet_address(String street_address) { this.street_address = street_address; }
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        public String getImage_url() { return image_url; }
        public void setImage_url(String image_url) { this.image_url = image_url; }
    }

    public static class MenuItemDTO {
        private Long item_id;
        private String item_name;
        private String description;
        private BigDecimal price;
        private String image_url;

        public Long getItem_id() { return item_id; }
        public void setItem_id(Long item_id) { this.item_id = item_id; }
        public String getItem_name() { return item_name; }
        public void setItem_name(String item_name) { this.item_name = item_name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
        public String getImage_url() { return image_url; }
        public void setImage_url(String image_url) { this.image_url = image_url; }
    }
}
