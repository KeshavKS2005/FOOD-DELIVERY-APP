-- Migration: Fix location/delivery logic for production-ready system
-- Run this against your FoodDelivery database

-- 1. Add serviceable_pincodes table
-- Each restaurant branch can serve multiple pincodes (delivery zone)
CREATE TABLE IF NOT EXISTS serviceable_pincodes (
    id SERIAL PRIMARY KEY,
    location_id INT REFERENCES restaurant_locations(location_id) ON DELETE CASCADE,
    pincode VARCHAR(10) NOT NULL,
    CONSTRAINT unique_location_pincode UNIQUE (location_id, pincode)
);

-- 2. Add price column to order_items to capture price at order time
ALTER TABLE order_items ADD COLUMN IF NOT EXISTS unit_price NUMERIC(10,2);

-- 3. Seed serviceable_pincodes from existing restaurant_locations
-- Each branch by default serves its own pincode
INSERT INTO serviceable_pincodes (location_id, pincode)
SELECT location_id, pincode FROM restaurant_locations
ON CONFLICT (location_id, pincode) DO NOTHING;
