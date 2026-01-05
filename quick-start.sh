#!/bin/bash

# Food Delivery Platform - Quick Start Script
# This script helps you get the platform running quickly

set -e

echo "🍔 Food Delivery Platform - Quick Start"
echo "========================================"
echo ""

# Check for required tools
echo "📋 Checking prerequisites..."

command -v docker >/dev/null 2>&1 || { echo "❌ Docker is required but not installed. Install from https://www.docker.com"; exit 1; }
command -v docker-compose >/dev/null 2>&1 || { echo "❌ Docker Compose is required but not installed."; exit 1; }

echo "✅ Docker found: $(docker --version)"
echo "✅ Docker Compose found: $(docker-compose --version)"
echo ""

# Check if .env file exists
if [ ! -f .env ]; then
    echo "📝 Creating .env file from template..."
    cp .env.example .env
    
    # Generate a secure JWT secret
    JWT_SECRET=$(openssl rand -base64 32 2>/dev/null || echo "PLEASE-CHANGE-THIS-TO-A-SECURE-RANDOM-STRING-AT-LEAST-32-CHARACTERS-LONG")
    
    # Update .env with generated secret
    if [ "$(uname)" == "Darwin" ]; then
        # macOS
        sed -i '' "s|JWT_SECRET=.*|JWT_SECRET=$JWT_SECRET|g" .env
    else
        # Linux
        sed -i "s|JWT_SECRET=.*|JWT_SECRET=$JWT_SECRET|g" .env
    fi
    
    echo "✅ .env file created with secure JWT secret"
    echo "⚠️  Please review and update .env with your own values!"
    echo ""
else
    echo "✅ .env file already exists"
    echo ""
fi

# Offer deployment options
echo "Choose deployment option:"
echo "1) Infrastructure only (PostgreSQL, MongoDB, Redis, Kafka, etc.)"
echo "2) Full platform (Infrastructure + all microservices)"
echo "3) Infrastructure + specific services (manual selection)"
echo ""
read -p "Enter choice [1-3]: " choice

case $choice in
    1)
        echo ""
        echo "🚀 Starting infrastructure services..."
        docker-compose up -d
        echo ""
        echo "✅ Infrastructure is running!"
        echo ""
        echo "📊 Available services:"
        echo "  - PostgreSQL: localhost:5432"
        echo "  - MongoDB: localhost:27017"
        echo "  - Redis: localhost:6379"
        echo "  - Kafka: localhost:9092"
        echo "  - Kafka UI: http://localhost:8090"
        echo "  - Prometheus: http://localhost:9090"
        echo "  - Grafana: http://localhost:3000 (admin/admin)"
        echo ""
        echo "🔧 Next steps:"
        echo "  1. Start microservices: cd <service> && mvn spring-boot:run"
        echo "  2. Start frontend: cd frontend-react && npm install && npm run dev"
        ;;
    2)
        echo ""
        echo "🚀 Building and starting full platform..."
        echo "⏳ This may take several minutes on first run..."
        echo ""
        docker-compose -f docker-compose-full.yml up -d --build
        echo ""
        echo "✅ Full platform is starting up!"
        echo ""
        echo "⏳ Waiting for services to be healthy (this may take 2-3 minutes)..."
        sleep 30
        echo ""
        echo "📊 Service Status:"
        docker-compose -f docker-compose-full.yml ps
        echo ""
        echo "🌐 Access points:"
        echo "  - Frontend: http://localhost"
        echo "  - API Gateway: http://localhost:8080"
        echo "  - Eureka Dashboard: http://localhost:8761"
        echo "  - Kafka UI: http://localhost:8090"
        echo "  - Grafana: http://localhost:3000 (admin/admin)"
        echo "  - Swagger UI (User Service): http://localhost:8081/swagger-ui.html"
        echo ""
        echo "📝 View logs: docker-compose -f docker-compose-full.yml logs -f [service-name]"
        echo "🛑 Stop platform: docker-compose -f docker-compose-full.yml down"
        ;;
    3)
        echo ""
        echo "🚀 Starting infrastructure first..."
        docker-compose up -d
        echo ""
        echo "Available services to build:"
        echo "  - eureka-server"
        echo " - api-gateway"
        echo "  - user-service"
        echo "  - restaurant-service"
        echo "  - order-service"
        echo "  - delivery-service"
        echo "  - payment-service"
        echo "  - ai-recommendation-service"
        echo "  - frontend"
        echo ""
        echo "To start a service: docker-compose -f docker-compose-full.yml up -d <service-name>"
        ;;
    *)
        echo "❌ Invalid choice"
        exit 1
        ;;
esac

echo ""
echo "🎉 Done! Your food delivery platform is ready!"
echo ""
echo "📖 For more information, see README.md and QUICKSTART.md"
