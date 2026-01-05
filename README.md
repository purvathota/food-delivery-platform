<div align="center">
  <img src="docs/logo.png" width="120" alt="Logo">
  <h1>🍔 SmartEats – AI-Driven Food Delivery Platform</h1>
  <p><i>Next-generation microservices ecosystem with AI recommendations & real-time tracking.</i></p>

  [![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.x-brightgreen)](https://spring.io/projects/spring-boot)
  [![React](https://img.shields.io/badge/React-18-blue)](https://react.dev/)
  [![Kubernetes](https://img.shields.io/badge/K8s-Ready-blue)](https://kubernetes.io/)
  [![License](https://img.shields.io/badge/License-MIT-yellow)](LICENSE)
  [![CI/CD Status](https://github.com/purvathota/food-delivery-platform/actions/workflows/ci-cd.yml/badge.svg?branch=master)](https://github.com/purvathota/food-delivery-platform/actions)
</div>

---

## 🌟 Overview

The **SmartEats – AI-Driven Food Delivery Platform** is a state-of-the-art microservices application designed for scale, reliability, and intelligence. It demonstrates modern architectural patterns including event-driven communication (Kafka), service discovery (Eureka), and machine learning integration (Tribuo).

### ✨ Key Features
- **🧠 AI-Driven Intelligience**: Personalized recommendations and smart ETA prediction.
- **🛰️ Real-time Tracking**: Live driver location updates via WebSockets.
- **🛡️ Cloud-Native Security**: JWT-based authentication and secure gateway.
- **🚀 Scalable DevOps**: Production-ready Kubernetes manifests and GitHub Actions.

## 🏗️ Architecture

```mermaid
graph TD
    subgraph Client
        React[React Frontend]
    end

    subgraph "API Gateway Layer"
        AG[Spring Cloud Gateway :8080]
    end

    subgraph "Microservices Layer"
        US[User Service :8081]
        RS[Restaurant Service :8082]
        OS[Order Service :8083]
        DS[Delivery Service :8084]
        PS[Payment Service :8085]
        AIS[AI Rec Service :8086]
    end

    subgraph "Infrastructure Layer"
        ES[Eureka Server :8761]
        Kafka[Apache Kafka :9092]
        DB[(PostgreSQL :5432)]
        Mongo[(MongoDB :27017)]
        Redis[(Redis :6379)]
    end

    React --> AG
    AG --> US & RS & OS & DS & PS & AIS
    US & RS & OS & DS & PS & AIS -.-> ES
    OS -- "Order Events" --> Kafka
    Kafka -- "Assignment" --> DS
    AIS -- "Intelligence" --> RS & US
    US & RS & OS & DS & PS --> DB
    AIS --> Mongo
```

---

## 🚀 Technology Stack

<details>
<summary><b>Backend (Microservices)</b></summary>

- **Java 17** + **Spring Boot 3.2.x**
- **Spring Cloud Gateway** (API Gateway)
- **Spring Cloud Netflix Eureka** (Service Discovery)
- **Apache Kafka** (Event-Driven Architecture)
- **Oracle Tribuo** (Java ML Library for Recommendations)
- **PostgreSQL** (Primary Relational Store)
- **MongoDB** (Storage for AI Models & Training Data)
- **Redis** (Distributed Caching)
- **WebSocket** (Real-time tracking of drivers)
- **Springdoc OpenAPI (Swagger)** (Interactive API documentation)
</details>

<details>
<summary><b>Frontend (Modern React)</b></summary>

- **React 18** with **Vite**
- **Redux Toolkit** (Global state for Auth, Cart, Orders)
- **Tailwind CSS** (Modern, responsive UI)
- **WebSocket API** (Real-time updates)
</details>

<details>
<summary><b>Infrastructure & DevOps</b></summary>

- **Docker** & **Docker Compose** (Local development & testing)
- **Kubernetes (K8s)** (Production-grade orchestration)
- **GitHub Actions** (CI/CD with Trivy security scanning)
- **Prometheus & Grafana** (Metrics & Dashboards)
- **Loki & Promtail** (Centralized Log management)
</details>

---

## 📦 Microservices Ecosystem

| Service | Responsibility | Port |
| :--- | :--- | :--- |
| **User Service** | Auth, Profiles, Preferences | `8081` |
| **Restaurant Service** | Menu & Availability | `8082` |
| **Order Service** | Checkout & Life-cycle | `8083` |
| **Delivery Service** | Driver Assignment & Tracking | `8084` |
| **Payment Service** | Transaction Processing | `8085` |
| **AI Service** | Recommendations & Predictions | `8086` |
| **API Gateway** | Routing & Rate Limiting | `8080` |
| **Eureka Server** | Service Registry | `8761` |

## 🧠 AI Features

### 1. Food Recommendation System
- **Collaborative Filtering**: Based on similar user preferences
- **Content-Based Filtering**: Cuisine, ingredients, dietary restrictions
- **Hybrid Approach**: Combined for better accuracy

### 2. Personalized Restaurant Ranking
Factors: User history, distance, delivery time, ratings, popularity

### 3. Delivery ETA Prediction
Machine learning model considering:
- Distance
- Traffic patterns
- Historical data
- Time of day

### 4. Dynamic Pricing & Offers
Predictive model for optimal discount strategies

---

## 🧠 AI & Machine Learning Capabilities

This platform incorporates sophisticated AI models to optimize every stage of the food delivery lifecycle.

### 1. Smart Recommendations
- **Collaborative Filtering**: Analyzing user patterns to suggest relevant restaurants.
- **Content-Based Filtering**: Matching user preferences (cuisine, dietary) with restaurant meta-data.

### 2. ETA Prediction Engine
Machine learning models (via Tribuo) trained on historical delivery data consider:
- 🗺️ Route distance and traffic patterns.
- ⏰ Time of day and kitchen prep latency.

### 3. Dynamic Optimization
- **Personalized Ranking**: Tailoring search results to individual tastes.
- **Dynamic Pricing**: (Experimental) Adjusting delivery fees based on real-time demand.

---

## 📋 Prerequisites

Before starting, ensure you have the following installed:
- **Java 17+** & **Maven 3.8+**
- **Node.js 18+** & **npm**
- **Docker Desktop** (with Kubernetes enabled)
- **kubectl** & **git**

## 🛠️ Quick Start

### 1. Clone the Repository

```bash
git clone <repository-url>
cd food-delivery-platform
```

### 2. Start Infrastructure (Kafka, Postgres, MongoDB, Redis)

```bash
docker-compose up -d
```

### 3. Build All Microservices

```bash
mvn clean install
```

### 4. Start Microservices

```bash
# Terminal 1 - API Gateway
cd api-gateway && mvn spring-boot:run

# Terminal 2 - User Service
cd user-service && mvn spring-boot:run

# Terminal 3 - Restaurant Service
cd restaurant-service && mvn spring-boot:run

# Terminal 4 - Order Service
cd order-service && mvn spring-boot:run

# Terminal 5 - Delivery Service
cd delivery-service && mvn spring-boot:run

# Terminal 6 - Payment Service
cd payment-service && mvn spring-boot:run

# Terminal 7 - AI Recommendation Service
cd ai-recommendation-service && mvn spring-boot:run
```

### 5. Start Frontend

```bash
cd frontend-react
npm install
npm run dev
```

Visit: **http://localhost:5173**

## 🔄 Kafka Topics

- `order-created`
- `order-delivered`
- `order-cancelled`
- `menu-updated`
- `payment-success`
- `payment-failed`
- `user-rating`
- `search-events`
- `delivery-location-update`

## 🌐 API Endpoints

### User Service (8081)
- `POST /api/users/register`
- `POST /api/users/login`
- `GET /api/users/{id}`
- `PUT /api/users/{id}/preferences`

### Restaurant Service (8082)
- `GET /api/restaurants`
- `GET /api/restaurants/{id}`
- `GET /api/restaurants/{id}/menu`
- `POST /api/restaurants` (Admin)

### Order Service (8083)
- `POST /api/orders`
- `GET /api/orders/{id}`
- `GET /api/orders/user/{userId}`
- `PUT /api/orders/{id}/status`

### AI Service (8086)
- `GET /ai/recommendations/{userId}`
- `GET /ai/restaurants/ranked?userId={id}&lat={lat}&lng={lng}`
- `GET /ai/eta/{orderId}`
- `GET /ai/offers/{userId}`

## 🐳 Docker Deployment

```bash
# Build all images
docker-compose -f docker-compose.full.yml build

# Run entire platform
docker-compose -f docker-compose.full.yml up
```

## ☸️ Kubernetes Deployment

The project includes production-ready manifests in the `k8s/` directory.

### 1. Setup Namespace & Config
```bash
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/secrets.yaml
```

### 2. Deploy Infrastructure
```bash
kubectl apply -f k8s/postgres.yaml
kubectl apply -f k8s/mongodb.yaml
kubectl apply -f k8s/rabbitmq.yaml
kubectl apply -f k8s/eureka.yaml
```

### 3. Deploy Application Services
```bash
kubectl apply -f k8s/
```

## 📊 Monitoring

Access Grafana: **http://localhost:3000**
- Username: `admin`
- Password: `admin`

Dashboards include:
- Microservices metrics
- Kafka consumer lag
- AI inference latency
- Order processing metrics

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run specific service tests
cd user-service && mvn test
```

---

<div align="center">
  <p>Built with ❤️ by <b>purvathota</b></p>
  <p><i>Contributing excellence to the open-source delivery ecosystem.</i></p>
</div>
