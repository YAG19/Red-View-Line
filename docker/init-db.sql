-- Initialize databases for each microservice
CREATE DATABASE auth_service_db;
CREATE DATABASE reddit_integration_db;
CREATE DATABASE review_management_db;
CREATE DATABASE product_registry_db;
CREATE DATABASE moderation_service_db;

-- Create users for each service (optional, for production use separate users)
-- For development, we'll use the main user for all services