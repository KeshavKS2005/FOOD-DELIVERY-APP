package com.example.FoodDelivery.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class RestaurantAuthService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Transactional
    public void registerRestaurant(
            String name, String email, String phone, String password,
            String cuisineType, String openingTime, String closingTime,
            String streetAddress, String city, String pincode,
            Double lat, Double lng, String imageUrl) throws Exception {

        List<Map<String, Object>> existing = jdbcTemplate.queryForList(
                "SELECT 1 FROM restaurant WHERE email = ?", email);
        if (!existing.isEmpty()) {
            throw new Exception("User already exists");
        }

        String hashedPassword = passwordEncoder.encode(password);

        jdbcTemplate.update(
            "INSERT INTO restaurant (restaurant_name, email, password_hash, phone_number, cuisine_type, " +
            "opening_time, closing_time, street_address, city, pincode, lat, long, image_url) " +
            "VALUES (?, ?, ?, ?, ?, ?::time, ?::time, ?, ?, ?, ?, ?, ?)",
            name, email, hashedPassword, phone, cuisineType,
            openingTime, closingTime, streetAddress, city, pincode, lat, lng, imageUrl
        );
    }

    public String loginRestaurant(String email, String password) throws Exception {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT * FROM restaurant WHERE email = ?", email);

        if (rows.isEmpty()) {
            throw new Exception("User not found");
        }

        Map<String, Object> restaurant = rows.get(0);
        String storedHash = (String) restaurant.get("password_hash");

        if (!passwordEncoder.matches(password, storedHash)) {
            throw new Exception("Invalid Password");
        }

        Integer restaurantId = (Integer) restaurant.get("restaurant_id");

        long expirationTime = 1000L * 60 * 60;
        java.security.Key key = io.jsonwebtoken.security.Keys.hmacShaKeyFor(jwtSecret.getBytes());

        return io.jsonwebtoken.Jwts.builder()
                .claim("id", restaurantId.toString())
                .claim("email", email)
                .claim("role", "restaurant")
                .setExpiration(new java.util.Date(System.currentTimeMillis() + expirationTime))
                .signWith(key)
                .compact();
    }
}
