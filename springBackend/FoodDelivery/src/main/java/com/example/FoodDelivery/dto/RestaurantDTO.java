package com.example.FoodDelivery.dto;

public class RestaurantDTO {
    private Long id;
    private Long location_id;
    private String restaurant_name;
    private String cuisine_type;
    private String image_url;
    private String city;
    private String street_address;
    private String pincode;
    private String distance_in_km;

    public RestaurantDTO() {}

    public RestaurantDTO(Long id, Long location_id, String restaurant_name, String cuisine_type, String image_url, String city, String street_address, String pincode, String distance_in_km) {
        this.id = id;
        this.location_id = location_id;
        this.restaurant_name = restaurant_name;
        this.cuisine_type = cuisine_type;
        this.image_url = image_url;
        this.city = city;
        this.street_address = street_address;
        this.pincode = pincode;
        this.distance_in_km = distance_in_km;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getLocation_id() { return location_id; }
    public void setLocation_id(Long location_id) { this.location_id = location_id; }

    public String getRestaurant_name() { return restaurant_name; }
    public void setRestaurant_name(String restaurant_name) { this.restaurant_name = restaurant_name; }

    public String getCuisine_type() { return cuisine_type; }
    public void setCuisine_type(String cuisine_type) { this.cuisine_type = cuisine_type; }

    public String getImage_url() { return image_url; }
    public void setImage_url(String image_url) { this.image_url = image_url; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getStreet_address() { return street_address; }
    public void setStreet_address(String street_address) { this.street_address = street_address; }

    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }

    public String getDistance_in_km() { return distance_in_km; }
    public void setDistance_in_km(String distance_in_km) { this.distance_in_km = distance_in_km; }
}
