# Fan-In Fan-Out Demo (Spring Boot + Docker Compose)

This project demonstrates a **Fan-In / Fan-Out architecture** using **Spring Boot (WebFlux)** microservices.

- **Fan-Out:** `order-service` makes parallel requests to multiple downstream services.
- **Fan-In:** responses from `inventory-service`, `billing-service`, and `notification-service` are aggregated into a single response.

---

## 📂 Project Structure

```
fan-in-fan-out/
├── order-service/          # Main service (fan-out + fan-in aggregation)
├── inventory-service/      # Mock inventory processor
├── billing-service/        # Mock billing processor
├── notification-service/   # Mock notification processor
├── docker-compose.yml      # Orchestrates all services
└── README.md
```

---

## 🚀 Prerequisites

- **Java 17+** installed
- **Maven 3.8+** installed
- **Docker + Docker Compose** installed

---

## ⚙️ Build Instructions

1. Clone the repo (or extract zip):

   ```bash
   git clone https://github.com/your-org/fan-in-fan-out-demo.git
   cd fan-in-fan-out
   ```

2. Build all services with Maven:

   ```bash
   mvn clean package -DskipTests
   ```

   This will generate `.jar` files in each service’s `target/` folder.

---

## 🐳 Run with Docker Compose

1. Build and start all services:

   ```bash
   docker-compose up --build
   ```

2. Verify containers are running:

   ```bash
   docker ps
   ```

   You should see:

   - `order-service` (port 8080)
   - `inventory-service` (port 8081)
   - `billing-service` (port 8082)
   - `notification-service` (port 8083)

---

## 📡 Example Request

Trigger an order request:

```bash
curl -X POST http://localhost:8080/order/123      -H "Content-Type: application/json"      -H "X-Correlation-Id: demo-req-001"
```

Sample Response:

```json
{
  "orderId": "123",
  "correlationId": "demo-req-001",
  "inventory": "Inventory updated",
  "billing": "Billing completed",
  "notification": "Notification sent",
  "durationMs": 275
}
```

---

## 🛑 Stop Services

```bash
docker-compose down
```

---

## 📖 Notes

- All downstream services are **dummy mocks** returning fixed responses.
- `order-service` demonstrates **parallel non-blocking requests** using `WebClient` + `Mono.zip`.
- Timeout for downstream calls is set to **5 seconds**.

---

## ✅ Next Steps

- Add persistent storage (e.g., PostgreSQL, MongoDB).
- Implement retries/circuit breakers with Resilience4j.
- Add centralized logging and distributed tracing (Zipkin/Jaeger).
