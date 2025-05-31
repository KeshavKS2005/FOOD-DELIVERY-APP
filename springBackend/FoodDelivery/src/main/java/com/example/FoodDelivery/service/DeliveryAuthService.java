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
public class DeliveryAuthService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Transactional
    public void registerDeliveryPartner(
            String name, String email, String password, String phone) throws Exception {

        List<Map<String, Object>> existing = jdbcTemplate.queryForList(
                "SELECT 1 FROM delivery_partner WHERE email = ?", email);
        if (!existing.isEmpty()) {
            throw new Exception("Delivery partner already exists with this email");
        }

        String hashedPassword = passwordEncoder.encode(password);


        jdbcTemplate.update(
            "INSERT INTO delivery_partner (name, email, password_hash, phone) VALUES (?, ?, ?, ?)",
            name, email, hashedPassword, phone
        );
    }

    public String loginDeliveryPartner(String email, String password, Double lat, Double lng) throws Exception {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT * FROM delivery_partner WHERE email = ?", email);

        if (rows.isEmpty()) {
            throw new Exception("Delivery partner not found");
        }

        Map<String, Object> deliveryPartner = rows.get(0);
        String storedHash = (String) deliveryPartner.get("password_hash");

        if (!passwordEncoder.matches(password, storedHash)) {
            throw new Exception("Invalid Password");
        }

        if (lat != null && lng != null) {
            jdbcTemplate.update("UPDATE delivery_partner SET lat = ?, long = ?, is_available = true WHERE email = ?", lat, lng, email);
        } else {
            jdbcTemplate.update("UPDATE delivery_partner SET is_available = true WHERE email = ?", email);
        }

        Integer deliveryId = (Integer) deliveryPartner.get("delivery_id");

        long expirationTime = 1000L * 60 * 60 * 24; // 24 hours
        java.security.Key key = io.jsonwebtoken.security.Keys.hmacShaKeyFor(jwtSecret.getBytes());

        return io.jsonwebtoken.Jwts.builder()
                .claim("id", deliveryId.toString())
                .claim("email", email)
                .claim("role", "delivery")
                .setExpiration(new java.util.Date(System.currentTimeMillis() + expirationTime))
                .signWith(key)
                .compact();
    }
}
