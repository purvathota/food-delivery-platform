# Quick Start Guide

This guide will help you get the Food Delivery Platform running locally.

## Prerequisites

Ensure you have the following installed:
- Java 17+
- Maven 3.8+
- Node.js 18+
- Docker & Docker Compose
- PostgreSQL 15+ (or use Docker)
- MongoDB 6+ (or use Docker)
- Redis 7+ (or use Docker)
- Apache Kafka 3.x (or use Docker)

## Step 1: Start Infrastructure

Start all infrastructure services using Docker Compose:

```bash
docker-compose up -d
```

This will start:
- PostgreSQL (port 5432)
- MongoDB (port 27017)
- Redis (port 6379)
- Apache Kafka (port 9092)
- Zookeeper (port 2181)
- Kafka UI (port 8090)
- Prometheus (port 9090)
- Grafana (port 3000)

**Verify services are running:**
```bash
docker-compose ps
```

## Step 2: Build All Microservices

From the project root directory:

```bash
mvn clean install
```

This will build all backend services.

## Step 3: Start Microservices

Open 7 separate terminal windows and start each service:

### Terminal 1: API Gateway
```bash
cd api-gateway
mvn spring-boot:run
```
**Runs on:** http://localhost:8080

### Terminal 2: User Service
```bash
cd user-service
mvn spring-boot:run
```
**Runs on:** http://localhost:8081

### Terminal 3: Restaurant Service
```bash
cd restaurant-service
mvn spring-boot:run
```
**Runs on:** http://localhost:8082

### Terminal 4: Order Service
```bash
cd order-service
mvn spring-boot:run
```
**Runs on:** http://localhost:8083

### Terminal 5: Delivery Service
```bash
cd delivery-service
mvn spring-boot:run
```
**Runs on:** http://localhost:8084

### Terminal 6: Payment Service
```bash
cd payment-service
mvn spring-boot:run
```
**Runs on:** http://localhost:8085

### Terminal 7: AI Recommendation Service
```bash
cd ai-recommendation-service
mvn spring-boot:run
```
**Runs on:** http://localhost:8086

## Step 4: Start Frontend

In a new terminal:

```bash
cd frontend-react
npm install  # First time only
npm run dev
```

**Access the app:** http://localhost:5173

## Step 5: Seed Test Data (Optional)

Add sample restaurants to the database:

```bash
chmod +x scripts/seed-data.sh
./scripts/seed-data.sh
```

Then run the curl commands shown to populate data.

## Step 6: Test the Application

1. **Open Browser:** http://localhost:5173
2. **Sign Up:** Create a new account
3. **Browse Restaurants:** View all available restaurants
4. **Get AI Recommendations:** See personalized recommendations based on your preferences
5. **Check ETA:** View AI-predicted delivery times
6. **Place Order:** Add items to cart and checkout

## Monitoring

### Kafka UI
View Kafka topics and messages: http://localhost:8090

### Grafana
View metrics dashboards: http://localhost:3000
- Username: `admin`
- Password: `admin`

### Prometheus
View raw metrics: http://localhost:9090

## API Testing

### Register a User
```bash
curl -X POST http://localhost:8080/api/users/register \
  -H 'Content-Type: application/json' \
  -d '{
    "email": "test@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe",
    "phone": "+1234567890"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/users/login \
  -H 'Content-Type: application/json' \
  -d '{
    "email": "test@example.com",
    "password": "password123"
  }'
```

### Get Restaurants
```bash
curl http://localhost:8080/api/restaurants
```

### Get AI Recommendations
```bash
curl http://localhost:8080/ai/recommendations/1
```

### Get ETA Prediction
```bash
curl "http://localhost:8080/ai/eta?restaurantLat=37.7749&restaurantLng=-122.4194&userLat=37.7849&userLng=-122.4094"
```

## Troubleshooting

### Port Already in Use
If you get port conflicts, check what's running:
```bash
lsof -i :8080  # Replace with your port
```

### Database Connection Issues
Make sure PostgreSQL is running:
```bash
docker-compose ps postgres
```

View logs:
```bash
docker-compose logs postgres
```

### Kafka Issues
Check Kafka status:
```bash
docker-compose logs kafka
```

### Maven Build Fails
Clear Maven cache:
```bash
mvn clean install -U
```

## Stopping Services

### Stop Microservices
Press `Ctrl+C` in each terminal window

### Stop Infrastructure
```bash
docker-compose down
```

To remove volumes as well:
```bash
docker-compose down -v
```

## Next Steps

- Read `README.md` for detailed architecture information
- Check `docs/` folder for API documentation
- Explore Kubernetes deployment in `k8s/` directory
- Review CI/CD pipeline in `.github/workflows/`

## Support

For issues or questions, please check the documentation or create an issue in the repository.

Happy coding! 🚀🍔
