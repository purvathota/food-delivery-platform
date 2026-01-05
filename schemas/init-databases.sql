-- Create databases for each microservice

CREATE DATABASE user_service_db;
CREATE DATABASE restaurant_service_db;
CREATE DATABASE order_service_db;
CREATE DATABASE delivery_service_db;
CREATE DATABASE payment_service_db;
CREATE DATABASE ai_service_db;

-- Grant privileges
GRANT ALL PRIVILEGES ON DATABASE user_service_db TO fooddelivery;
GRANT ALL PRIVILEGES ON DATABASE restaurant_service_db TO fooddelivery;
GRANT ALL PRIVILEGES ON DATABASE order_service_db TO fooddelivery;
GRANT ALL PRIVILEGES ON DATABASE delivery_service_db TO fooddelivery;
GRANT ALL PRIVILEGES ON DATABASE payment_service_db TO fooddelivery;
GRANT ALL PRIVILEGES ON DATABASE ai_service_db TO fooddelivery;
