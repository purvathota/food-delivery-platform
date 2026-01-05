#!/bin/bash

# Food Delivery Platform - Data Seeding Script
# This script populates the services with sample data for demonstration.

BASE_URL="http://localhost:8080" # API Gateway
# If running services directly:
# USER_SVC="http://localhost:8081"
# REST_SVC="http://localhost:8082"
# ORDER_SVC="http://localhost:8083"

echo "🌱 Starting data seeding..."

# 1. Register a Test User
echo "👤 Registering test user..."
curl -s -X POST "http://localhost:8081/api/users/register" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "demo@example.com",
    "password": "password123",
    "firstName": "Demo",
    "lastName": "User",
    "phone": "+15550001111"
  }'
echo -e "\n✅ User registered."

# 2. Seed Restaurants
echo "🍕 Seeding restaurants..."
RESTAURANTS='[
  {
    "name": "Pizza Planet",
    "description": "Best pizza in the galaxy",
    "cuisine": "Italian",
    "address": "123 Star Ln, San Francisco",
    "latitude": 37.7749,
    "longitude": -122.4194,
    "phone": "+1-415-555-0100",
    "rating": 4.8,
    "isOpen": true
  },
  {
    "name": "Sushi Zen",
    "description": "Traditional Japanese dining",
    "cuisine": "Japanese",
    "address": "456 Market St, San Francisco",
    "latitude": 37.7849,
    "longitude": -122.4094,
    "phone": "+1-415-555-0101",
    "rating": 4.9,
    "isOpen": true
  },
  {
    "name": "Wok n Roll",
    "description": "Fast and tasty fusion",
    "cuisine": "Asian",
    "address": "789 Mission St, San Francisco",
    "latitude": 37.7649,
    "longitude": -122.4294,
    "phone": "+1-415-555-0102",
    "rating": 4.5,
    "isOpen": true
  }
]'

echo "$RESTAURANTS" | jq -c '.[]' | while read restaurant; do
  curl -s -X POST "http://localhost:8082/api/restaurants" \
    -H "Content-Type: application/json" \
    -d "$restaurant"
  echo -n "."
done
echo -e "\n✅ Restaurants seeded."

# 3. Add Menu Items to Pizza Planet (ID 1)
echo "🍔 Adding menu items..."
curl -s -X POST "http://localhost:8082/api/restaurants/1/menu" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Margherita Pizza",
    "description": "Tomato, mozzarella, basil",
    "price": 12.99,
    "category": "Pizza",
    "isAvailable": true
  }'
curl -s -X POST "http://localhost:8082/api/restaurants/1/menu" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Pepperoni Feast",
    "description": "Loaded with pepperoni",
    "price": 14.99,
    "category": "Pizza",
    "isAvailable": true
  }'
echo -e "\n✅ Menu items added."

echo "🎉 Seeding completed successfully!"
echo "You can now login with demo@example.com / password123"
