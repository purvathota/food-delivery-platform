# 🚀 SmartEats - Quick Start Guide

This guide provides detailed instructions to set up the **SmartEats Food Delivery Platform** locally for development and testing.

## 📋 Prerequisites

Ensure you have the following installed on your machine:

1.  **Java Development Kit (JDK) 17**: [Download Here](https://www.oracle.com/java/technologies/downloads/#java17)
    *   Verify: `java -version`
2.  **Node.js 18+ & npm**: [Download Here](https://nodejs.org/en/download/)
    *   Verify: `node -v` && `npm -v`
3.  **Docker Desktop**: [Download Here](https://www.docker.com/products/docker-desktop/)
    *   **Important**: Ensure `Docker Compose` is available.
    *   Verify: `docker -v` && `docker-compose -v`
4.  **Git**: [Download Here](https://git-scm.com/downloads)

---

## 🛠️ Step-by-Step Setup

### 1. Clone the Repository
```bash
git clone <repository-url>
cd food-delivery-platform
```

### 2. Build Microservices
We use Maven to build the backend services. The wrapper script ensures you use the correct Maven version.
```bash
./mvnw clean install -DskipTests
```
*Tip: `-DskipTests` speeds up the build by skipping unit tests. Remove it if you want to run validations.*

### 3. Run the Platform
You have two options to start the application:

#### Option A: Interactive Script (Recommended)
This script helps you choose between full platform or infrastructure-only modes.
```bash
./quick-start.sh
```
*   Select **Option 2** to run everything (Frontend + Backend + DBs).

#### Option B: Manual Docker Compose
If you prefer standard Docker commands:
```bash
# Start all services in the background
docker-compose -f docker-compose-full.yml up -d --build
```

### 4. Verify Installation
Once the containers are up, check the status:
```bash
docker-compose -f docker-compose-full.yml ps
```
All services (`user-service`, `restaurant-service`, `postgres`, etc.) should be in `Up (healthy)` state.
*Note: It may take 2-3 minutes for all services to fully start and register with Eureka.*

---

## 🌐 Access Points

| Component | URL | Credentials ( Default) |
| :--- | :--- | :--- |
| **Frontend App** | [http://localhost](http://localhost) | N/A |
| **API Gateway** | [http://localhost:8080](http://localhost:8080) | N/A |
| **Service Registry** | [http://localhost:8761](http://localhost:8761) | N/A |
| **Kafka UI** | [http://localhost:8090](http://localhost:8090) | N/A |
| **Grafana** | [http://localhost:3000](http://localhost:3000) | `admin` / `admin` |
| **Prometheus** | [http://localhost:9090](http://localhost:9090) | N/A |

---

## 🐛 Troubleshooting

### Port Conflicts
If you see errors like `Bind for 0.0.0.0:8080 failed: port is already allocated`:
1.  Check what's running on port 8080: `lsof -i :8080`
2.  Stop the conflicting service or update `.env` file to change the port (e.g., `API_GATEWAY_PORT=8088`).

### Services Not Connecting
*   Ensure all containers are in the same network (`food-delivery-network`).
*   Check logs for specific errors:
    ```bash
    docker-compose -f docker-compose-full.yml logs -f user-service
    ```

### Frontend Not Loading
*   If `http://localhost` isn't working, try `http://localhost:3000` if you are running it outside Docker.
*   Inside Docker, it maps port 80 to container port 80.

### Rebuilding for Changes
If you modify code, you must rebuild the specific service image:
```bash
./mvnw clean package -pl user-service -am -DskipTests
docker-compose -f docker-compose-full.yml up -d --build user-service
```
 
