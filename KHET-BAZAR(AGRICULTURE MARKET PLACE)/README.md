<div align="center">

# 🌾 Agriculture Marketplace

**From farm listing to delivered order.**

Produce listings and stock, buyer orders, simulated payments, order tracking, and in-app notifications.

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring](https://img.shields.io/badge/Spring-Microservices-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![React](https://img.shields.io/badge/React-Vite-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![MySQL](https://img.shields.io/badge/MySQL-Database-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Kafka](https://img.shields.io/badge/Apache_Kafka-Events-231F20?style=for-the-badge&logo=apachekafka&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)

[Features](#-features) • [Quick Start](#-quick-start) • [Architecture](#-architecture) • [API](#-api-reference) • [Testing](#-testing) • [Roadmap](#-limitations-and-roadmap)

</div>

---

## ✨ Features

| 👨‍🌾 Farmers | 🛒 Buyers |
|---|---|
| Farm profile | Server-side cart and checkout |
| Create, edit, and deactivate products | Test-mode payment |
| Available and reserved stock | Order list and timeline |
| Incoming orders and status updates | Cancel own orders until shipping |
| Sales summaries and CSV reports | Notifications and account profile |

**Public access:** product categories, latest listings, search and filters, product details, registration, and login.

**Account roles:** `FARMER`, `CUSTOMER`, `RETAILER`, `WHOLESALER`

### Order rules

- 🧺 Checkout creates **one order per farmer**.
- 🏷️ Prices and minimum quantities come from `product-service`, and order lines keep a **price snapshot**.
- 🔒 Stock is reserved for **all items in an order, or none**.
- ⏱️ Reservations **expire after 15 minutes**.
- ↩️ Payment failure, cancellation, and expiry **release stock**. Cancellation also updates the order timeline.

## 🧰 Tech stack

| Layer | Technology |
|---|---|
| Frontend | React, Vite |
| Backend | Java 21, Spring (Maven multi-module), Spring Cloud Gateway |
| Data | MySQL (one schema per service), Flyway migrations |
| Messaging | Apache Kafka (KRaft), database outbox pattern |
| Security | JWT, BCrypt, role-based method security |
| Local infrastructure | Docker Compose |

## 🚀 Quick start

### Prerequisites

Java 21 · Maven · Node.js and npm · Docker Desktop with Compose · Python (only for demo data)

### 1. Configure the environment

Review `.env.example`, then create a private `.env` file in the project root. Git ignores it.

> [!IMPORTANT]
> Set `JWT_SECRET` to the same strong, random value for the auth service, the gateway, and all downstream services. Docker Compose reads `.env`, but Spring processes started from a terminal **do not** load it automatically.

### 2. Start everything (Windows PowerShell)

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\start_app.ps1
```

This starts MySQL, Kafka, all 8 backend services, and the frontend. Then open **http://localhost:5173**.

### 3. Add demo data (optional)

```powershell
python scripts/seed_demo.py
```

This adds fictional Andhra Pradesh farmers, listings, stock, and buyer activity through the gateway APIs. Image sources and licenses are in [docs/IMAGE-CREDITS.md](docs/IMAGE-CREDITS.md).

### 4. Stop

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\stop_app.ps1
```

Add `-StopDocker` to stop the containers too.

<details>
<summary><b>🔧 Manual setup, step by step</b></summary>

<br>

**Start infrastructure** from the project root:

```powershell
docker-compose up -d
```

MySQL is published on port `13306` and Kafka on `9094`. Wait for MySQL to become healthy. `docker/mysql/init/01-create-schemas.sql` creates the seven service schemas and grants access to the `marketplace` user.

**Build the backend** from `backend`:

```powershell
mvn -pl api-gateway,auth-service,farmer-service,product-service,inventory-service,order-service,payment-service,notification-service -am package
```

**Run each service** from `backend`, in a separate terminal:

```powershell
mvn -pl auth-service spring-boot:run
mvn -pl farmer-service spring-boot:run
mvn -pl product-service spring-boot:run
mvn -pl inventory-service spring-boot:run
mvn -pl order-service spring-boot:run
mvn -pl payment-service spring-boot:run
mvn -pl notification-service spring-boot:run
mvn -pl api-gateway spring-boot:run
```

**Start the frontend** from `frontend`:

```powershell
npm install
npm run dev
```

Vite proxies `/api` to `http://localhost:8080`.

**Connection defaults**

| Setting | Default | Override with |
|---|---|---|
| Database address | `localhost:13306` | `DB_URL` |
| Database user | `marketplace` | `DB_USER` |
| Database password | `marketplace` | `DB_PASSWORD` |
| Kafka | `localhost:9094` | `KAFKA_BOOTSTRAP_SERVERS` |

If you set `MYSQL_PASSWORD` in `.env`, use the same value for `DB_PASSWORD` in each service terminal.

</details>

## 🧩 Architecture

```mermaid
flowchart LR
  Browser[React and Vite<br/>localhost:5173] -->|/api/**| Gateway[Spring Cloud Gateway<br/>:8080]
  Gateway --> Auth[auth-service<br/>:8081]
  Gateway --> Farmer[farmer-service<br/>:8082]
  Gateway --> Product[product-service<br/>:8083]
  Gateway --> Inventory[inventory-service<br/>:8084]
  Gateway --> Order[order-service<br/>:8085]
  Gateway --> Payment[payment-service<br/>:8086]
  Gateway --> Notify[notification-service<br/>:8087]
  Auth --> DB1[(auth_service)]
  Farmer --> DB2[(farmer_service)]
  Product --> DB3[(product_service)]
  Inventory --> DB4[(inventory_service)]
  Order --> DB5[(order_service)]
  Payment --> DB6[(payment_service)]
  Notify --> DB7[(notification_service)]
  Inventory <--> Kafka[(Kafka)]
  Order <--> Kafka
  Payment --> Kafka
  Notify --> Kafka
  Order -->|product lookup| Product
  Inventory -->|owner lookup| Product
  Payment -->|order lookup| Order
```

**Data ownership:** each service owns its schema and never queries another service's tables. IDs such as `farmer_id`, `product_id`, `buyer_id`, and `order_id` travel through API calls and events, with no cross-schema foreign keys.

### 🔐 Security

- Passwords are hashed with BCrypt.
- The gateway and every service validate the JWT. Services enforce role permissions and check gateway identity headers against the verified token.
- The gateway strips client-supplied `X-User-*` headers before adding authenticated `X-User-Id` and `X-User-Role`.
- Downstream services bind to `127.0.0.1`, leaving the gateway as the browser-facing API.
- CORS is configured for `http://localhost:5173`.
- No production default secret is provided.

## 🔄 Event flow

Order, inventory, and payment write to **outbox tables** before publishing. Consumers record processed event IDs or notification receipts to ignore repeats.

```mermaid
flowchart TD
  Checkout[Buyer checkout] -->|order.created| Inventory[Inventory reserves all items]
  Inventory -->|stock.reserved| Order[Order becomes AWAITING_PAYMENT]
  Inventory -->|stock.rejected| Cancel[Order becomes CANCELLED]
  BuyerPay[Buyer selects demo outcome] -->|payment.completed| Order2[Order becomes CONFIRMED]
  BuyerPay -->|payment.failed| Inventory2[Inventory releases reservation]
  Inventory2 -->|payment.failed| Cancel2[Order becomes CANCELLED]
  Expiry[15-minute reservation expiry] -->|order.cancelled| Inventory3[Inventory releases reservation]
  Expiry --> Cancel3[Order becomes CANCELLED]
  Farmer[Farmer advances order status] -->|order.status.changed| Buyer[Buyer and farmer notifications]
  Checkout --> Notifications[Notification consumer]
  Inventory --> Notifications
  Order2 --> Notifications
  BuyerPay --> Notifications
  Cancel --> Notifications
  Cancel2 --> Notifications
  Cancel3 --> Notifications
  Farmer --> Notifications
```

**Topics:** `order.created` · `stock.reserved` · `stock.rejected` · `payment.completed` · `payment.failed` · `order.cancelled` · `order.status.changed`

Events include `eventId` and `orderId`.

**Order statuses**

`PENDING_STOCK` → `AWAITING_PAYMENT` → `CONFIRMED` → `PACKED` → `SHIPPED` → `DELIVERED`, or `CANCELLED`

## 📊 Database design

Tables and foreign keys from the current Flyway migrations. Select a service to expand it.

<details>
<summary><b>Auth</b></summary>

```mermaid
erDiagram
  users {
    binary id PK
    varchar email UK
    varchar password_hash
    varchar role
    varchar name
    varchar phone
    varchar delivery_address
  }
```

</details>

<details>
<summary><b>Farmer</b></summary>

```mermaid
erDiagram
  farmer_profiles {
    binary id PK
    varchar farm_name
    varchar village
    varchar district
    varchar state
    varchar bank_name
    varchar bank_ifsc
    varchar bank_account_number
  }
  farmer_crops {
    binary farmer_id FK
    varchar crop
  }
  farmer_profiles ||--o{ farmer_crops : has
```

</details>

<details>
<summary><b>Product</b></summary>

```mermaid
erDiagram
  products {
    binary id PK
    binary farmer_id
    varchar name
    varchar category
    varchar description
    decimal price_per_kg
    decimal minimum_order_quantity_kg
    boolean organic
    date harvest_date
    varchar image
    varchar farmer_district
    boolean active
  }
```

</details>

<details>
<summary><b>Inventory</b></summary>

```mermaid
erDiagram
  product_stock {
    binary product_id PK
    binary farmer_id
    decimal available_kg
    decimal reserved_kg
    bigint version
  }
  stock_reservations {
    binary order_id PK
    binary buyer_id
    binary farmer_id
    varchar status
    timestamp reserved_at
    timestamp expires_at
    bigint version
  }
  reservation_items {
    binary id PK
    binary order_id FK
    binary product_id FK
    decimal quantity_kg
  }
  processed_events {
    binary event_id PK
    varchar type
    timestamp processed_at
  }
  inventory_outbox {
    binary id PK
    varchar topic
    json payload
    timestamp created_at
    timestamp published_at
  }
  stock_reservations ||--o{ reservation_items : contains
  product_stock ||--o{ reservation_items : reserves
```

</details>

<details>
<summary><b>Orders</b></summary>

```mermaid
erDiagram
  cart_items {
    binary id PK
    binary buyer_id
    binary product_id
    decimal quantity_kg
    timestamp updated_at
  }
  marketplace_orders {
    binary id PK
    binary buyer_id
    varchar buyer_role
    binary farmer_id
    decimal total
    varchar status
    timestamp created_at
    bigint version
  }
  order_lines {
    binary id PK
    binary order_id FK
    binary product_id
    varchar product_name
    decimal quantity_kg
    decimal price_per_kg
    decimal subtotal
  }
  order_timeline {
    binary id PK
    binary order_id FK
    varchar status
    timestamp occurred_at
    varchar note
  }
  processed_events {
    binary event_id PK
    varchar topic
    timestamp processed_at
  }
  order_outbox {
    binary id PK
    varchar topic
    json payload
    timestamp created_at
    timestamp published_at
  }
  marketplace_orders ||--|{ order_lines : contains
  marketplace_orders ||--o{ order_timeline : records
```

</details>

<details>
<summary><b>Payments</b></summary>

```mermaid
erDiagram
  payments {
    binary id PK
    binary order_id UK
    binary buyer_id
    decimal amount
    varchar method
    varchar outcome
    timestamp created_at
  }
  payment_outbox {
    binary id PK
    varchar topic
    json payload
    timestamp created_at
    timestamp published_at
  }
```

</details>

<details>
<summary><b>Notifications</b></summary>

```mermaid
erDiagram
  notifications {
    binary id PK
    binary event_id
    binary recipient_id
    varchar recipient_role
    binary order_id
    varchar type
    varchar message
    timestamp created_at
    timestamp read_at
  }
  notification_event_receipts {
    binary event_id PK
    varchar topic
    timestamp processed_at
  }
```

</details>

## 📡 API reference

**Base URL:** `http://localhost:8080/api`

**JWT** means the header `Authorization: Bearer <accessToken>`. Only registration, login, and product `GET` routes are public.

<details open>
<summary><b>Auth and farmer profile</b></summary>

| Method | Path | Access | Purpose |
|---|---|---|---|
| `POST` | `/auth/register` | Public | Create a farmer or buyer account |
| `POST` | `/auth/login` | Public | Get an access token |
| `GET` | `/auth/profile` | JWT | View own profile |
| `PUT` | `/auth/profile` | JWT | Edit name, phone, delivery address |
| `POST` | `/farmers/me` | Farmer | Create farm profile |
| `GET` | `/farmers/me` | Farmer | View farm profile |
| `PUT` | `/farmers/me` | Farmer | Edit profile (account number masked in responses) |

</details>

<details>
<summary><b>Products and inventory</b></summary>

| Method | Path | Access | Purpose |
|---|---|---|---|
| `GET` | `/products/categories` | Public | List categories |
| `GET` | `/products` | Public | Browse and filter |
| `GET` | `/products/{productId}` | Public | View an active product |
| `POST` | `/products` | Farmer | Create a product |
| `PUT` | `/products/{productId}` | Owning farmer | Edit a product |
| `PATCH` | `/products/{productId}/deactivate` | Owning farmer | Deactivate a product |
| `GET` | `/inventory/products/{productId}` | JWT | View available and reserved kg |
| `PUT` | `/inventory/products/{productId}` | Owning farmer | Set available kg |

**Filters:** `keyword`, `category`, `minPrice`, `maxPrice`, `organic`, `district`, `sortBy`, `direction`, `page`, `size`

**Categories:** Rice, Wheat, Pulses, Vegetables, Fruits, Spices. Prices are per kg (`BigDecimal`), and quantities are in kg.

</details>

<details>
<summary><b>Cart and orders</b></summary>

| Method | Path | Access | Purpose |
|---|---|---|---|
| `GET` | `/cart` | Buyer | View cart |
| `POST` | `/cart/items` | Buyer | Add `{productId, quantityKg}` |
| `PUT` | `/cart/items/{productId}` | Buyer | Set quantity |
| `DELETE` | `/cart/items/{productId}` | Buyer | Remove item |
| `POST` | `/orders/checkout` | Buyer | Create one order per farmer |
| `GET` | `/orders` | Buyer | List own orders |
| `GET` | `/orders/{orderId}` | Buyer or owning farmer | View order and timeline |
| `GET` | `/orders/farmer` | Farmer | List incoming orders |
| `PUT` | `/orders/{orderId}/status?status=PACKED` | Owning farmer | Advance `CONFIRMED` → `PACKED` → `SHIPPED` → `DELIVERED` |
| `GET` | `/orders/farmer/reports` | Farmer | Revenue, status counts, monthly sales, top products |
| `GET` | `/orders/farmer/reports.csv` | Farmer | Download CSV |

</details>

<details>
<summary><b>Payments and notifications</b></summary>

| Method | Path | Access | Purpose |
|---|---|---|---|
| `GET` | `/payments/test-mode` | JWT | List simulated methods and outcomes |
| `POST` | `/payments/orders/{orderId}` | Buyer who owns the order | Submit `{method, outcome}` |
| `GET` | `/notifications?unreadOnly=true` | JWT | List own notifications (filter optional) |
| `PATCH` | `/notifications/{notificationId}/read` | JWT | Mark one as read |
| `PATCH` | `/notifications/read-all` | JWT | Mark all as read |

</details>

## 🧪 Testing

**Backend**, from `backend`:

```powershell
mvn -pl api-gateway,auth-service,farmer-service,product-service,inventory-service,order-service,payment-service,notification-service -am test
```

**Frontend**, from `frontend`:

```powershell
npm test
npm run build
```

## 🚧 Limitations and roadmap

| Area | Today | Possible future work |
|---|---|---|
| Payments | Simulated UPI, card, and net banking with selectable success or failure. No card details stored. | Payment provider integration |
| Delivery | Manual status updates by the farmer | Carrier tracking, live location, delivery proof |
| Images | Image URLs only | Upload and media storage |
| Notifications | In-app only | Email, SMS, push |
| Kafka | Single local KRaft broker | Replicated production cluster |
| Deployment | Local defaults unless environment variables are supplied | Deployment automation |

> [!WARNING]
> Configure your own secrets and infrastructure before deploying.

---

<div align="center">

**WTN-FULL-STACK**

</div>