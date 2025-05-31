package com.example.FoodDelivery.service;

import com.example.FoodDelivery.entity.Customer;
import com.example.FoodDelivery.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${jwt.secret}")
    private String jwtSecret;

    public void registerCustomer(Customer customer) throws Exception {
        Optional<Customer> existingCustomer = customerRepository.findByEmail(customer.getEmail());
        if (existingCustomer.isPresent()) {
            throw new Exception("Email already exists");
        }
        customer.setPassword(passwordEncoder.encode(customer.getPassword()));
        customerRepository.save(customer);
    }

    public String loginUser(String email, String password) throws Exception {
        Optional<Customer> userOpt = customerRepository.findByEmail(email);
        if (!userOpt.isPresent()) {
            throw new Exception("Invalid Credentials");
        }

        Customer user = userOpt.get();
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new Exception("Invalid Credentials");
        }

        long expirationTime = 1000 * 60 * 60;
        java.security.Key key = io.jsonwebtoken.security.Keys.hmacShaKeyFor(jwtSecret.getBytes());

        String token = io.jsonwebtoken.Jwts.builder()
                .claim("id", user.getId())
                .claim("email", user.getEmail())
                .claim("role", "customer")
                .setExpiration(new java.util.Date(System.currentTimeMillis() + expirationTime))
                .signWith(key)
                .compact();

        return token;
    }
}
