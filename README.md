<div align="center">
  <img src="docs/logo.png" alt="SmartEats Logo" width="100" height="auto" />
  <h1>🍔 SmartEats – Event-Driven Food Delivery Backend Platform</h1>
  <p>
    Next-generation microservices ecosystem for food delivery with AI-powered recommendations & ETA prediction.
  </p>

  <p>
    <img src="https://img.shields.io/badge/Java-17-orange" alt="Java 17" />
    <img src="https://img.shields.io/badge/Spring%20Boot-3.2-green" alt="Spring Boot 3.2" />
    <img src="https://img.shields.io/badge/React-18-blue" alt="React 18" />
    <img src="https://img.shields.io/badge/AI-Tribuo-purple" alt="Tribuo" />
    <img src="https://img.shields.io/badge/License-MIT-grey" alt="License" />
  </p>
</div>

## 🌟 Overview
The **SmartEats – Event-Driven Food Delivery Backend Platform** is a state-of-the-art microservices application designed for scale, reliability, and intelligence in the on-demand food delivery industry. It demonstrates modern architectural patterns including event-driven communication (Kafka), machine learning integration (Tribuo) and database segregation (Postgres, Mongo).

## ✨ Key Features
*   🧠 **AI-Driven Intelligence**: Personalized restaurant recommendations, dynamic ETA prediction, and partial smart offers.
*   📦 **Smart Order Management**: Real-time order tracking, status updates via Kafka events.
*   🍽️ ** comprehensive Restaurant Management**: Granular control over menus, pricing, and availability.
*   🛡️ **Secure & Scalable**: Microservices architecture with API Gateway, Eureka Discovery, and JWT authentication.
*   🚀 **Modern Tech Stack**: Production-ready setup with Docker Compose, multiple database types (SQL/NoSQL), and React frontend.

## 🏗️ Architecture

### 🚀 Technology Stack
*   **Backend (Microservices)**: Java 17, Spring Boot 3.2, Spring Cloud (Gateway, Eureka)
*   **Frontend**: Modern React 18, Vite, Redux Toolkit, TailwindCSS
*   **AI/ML**: Oracle Tribuo (Planned/Integrated for Classification & Regression), Rule-based Logic
*   **Infrastructure**: Docker, PostgreSQL, MongoDB, Redis, Zookeeper, Kafka, Prometheus, Grafana

### 📦 Microservices Ecosystem

| Service | Responsibility | Port |
| :--- | :--- | :--- |
| **API Gateway** | Central entry point, routing, rate limiting | `8080` |
| **User Service** | User management, Authentication (JWT), Profiles | `8081` |
| **Restaurant Service** | Restaurant management, Menu retrieval | `8082` |
| **Order Service** | Order lifecycle, Status tracking | `8083` |
| **Delivery Service** | Driver assignment, Logistics | `8084` |
| **Payment Service** | Payment processing (Mock) | `8085` |
| **AI Service** | Recommendations, ETA, Offers | `8086` |
| **Frontend** | User Interface (React) | `80` (Docker) / `3000` (Dev) |
| **Eureka Server** | Service Discovery | `8761` |

## 🧠 AI Features

#### 1. Restaurant Recommendation Engine
*   **Logic**: Analysis of user preferences and order history (Planned integration with Tribuo).
*   **Goal**: Personalize the home screen feed for higher conversion.
*   **Endpoint**: `GET /api/ai/recommendations/{userId}`

#### 2. ETA Prediction
*   **Inputs**: Distance (Haversine), Traffic Multipliers.
*   **Goal**: Provide accurate delivery estimates to users before they order.
*   **Endpoint**: `GET /api/ai/eta`

#### 3. Smart Marketing Offers
*   **Logic**: Rule-based targeting.
*   **Goal**: Retain users with highly relevant discounts.
*   **Endpoint**: `GET /api/ai/offers/{userId}`

## 📋 Prerequisites
Before starting, ensure you have the following installed:
*   Java 17+
*   Node.js 18+ & npm
*   Docker Desktop (with Compose)
*   Git

## 🛠️ Quick Start

### 1. Clone the Repository
```bash
git clone <repository-url>
cd food-delivery-platform
```

### 2. Build All Microservices
We have included a specific script to help you get started, but standard Maven works too:
```bash
./mvnw clean install -DskipTests
```

### 3. Start Infrastructure & Services
You can use the interactive quick-start script:
```bash
./quick-start.sh
```
*Select **Option 2** for the full platform.*

Or run manually with Docker Compose:
```bash
docker-compose -f docker-compose-full.yml up --build -d
```
*Note: This starts Postgres, MongoDB, Redis, Kafka, Zookeeper, all backend services, and the React frontend.*

### 4. Access the Application
*   **Frontend**: http://localhost (or via Gateway at http://localhost:8080)
*   **Eureka Dashboard**: http://localhost:8761
*   **Kafka UI**: http://localhost:8090

## 🔄 Kafka Topics
*   `order-created` (New order placement)
*   `payment-processed` (Payment confirmation)
*   `delivery-updates` (Driver location/status changes)

## 🌐 API Endpoints
All endpoints are accessible via the **API Gateway (8080)**.

### User Service
*   `POST /api/users/register` - Register new user
*   `POST /api/users/login` - Authenticate & get Token

### Restaurant Service
*   `GET /api/restaurants` - List all restaurants
*   `GET /api/restaurants/{id}/menu` - Get menu items

### Order Service
*   `POST /api/orders` - Create order
*   `GET /api/orders/{id}` - Get order details

### AI Service
*   `GET /api/ai/recommendations/{userId}` - Get smart recommendations
*   `GET /api/ai/eta` - Predict delivery time

## 🐳 Docker Deployment
The project is fully containerized. To view logs for a specific service:
```bash
docker-compose -f docker-compose-full.yml logs -f <service-name>
```
Example: `docker-compose -f docker-compose-full.yml logs -f ai-recommendation-service`

---

<div align="center">
  <p>Built with ❤️ by <b>purvathota</b></p>
  <p><i>Contributing excellence to the open-source delivery ecosystem.</i></p>
</div>