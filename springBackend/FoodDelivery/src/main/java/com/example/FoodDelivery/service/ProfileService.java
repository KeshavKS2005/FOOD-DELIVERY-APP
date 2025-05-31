package com.example.FoodDelivery.service;

import com.example.FoodDelivery.entity.Customer;
import com.example.FoodDelivery.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class ProfileService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${jwt.secret}")
    private String jwtSecret;

    public Customer getCustomerFromContext() throws Exception {
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new Exception("Unauthorized access.");
        }
        
        String customerIdStr = (String) auth.getPrincipal();
        UUID customerId = UUID.fromString(customerIdStr);
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new Exception("User not found."));
    }

    public Customer updateCustomerProfile(Map<String, String> updates) throws Exception {
        Customer customer = getCustomerFromContext();

        String currentPassword = updates.get("current_password");
        String newPassword = updates.get("new_password");

        if (updates.containsKey("email")) {
            throw new Exception("Email address cannot be changed.");
        }

        if (currentPassword != null && !currentPassword.isEmpty() && newPassword != null && !newPassword.isEmpty()) {
            if (!passwordEncoder.matches(currentPassword, customer.getPassword())) {
                throw new Exception("Incorrect current password.");
            }
            customer.setPassword(passwordEncoder.encode(newPassword));
        }

        if (updates.containsKey("customer_name")) customer.setCustomer_name(updates.get("customer_name"));
        if (updates.containsKey("phone")) customer.setPhone(updates.get("phone"));
        if (updates.containsKey("address")) customer.setAddress(updates.get("address"));
        if (updates.containsKey("pincode")) customer.setPincode(updates.get("pincode"));

        return customerRepository.save(customer);
    }
}
