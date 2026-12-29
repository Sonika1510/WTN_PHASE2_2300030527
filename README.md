# Agriculture Marketplace (KhetBazar)
**From farm listing to delivered order.**

Produce listings and stock, buyer orders, simulated payments, order tracking, and in-app notifications.

![Java](https://img.shields.io/badge/Java-21-orange) ![Spring](https://img.shields.io/badge/Spring-Boot%20%2F%20Cloud-brightgreen) ![React](https://img.shields.io/badge/React-Vite-blue) ![MySQL](https://img.shields.io/badge/MySQL-8.0-blue) ![Kafka](https://img.shields.io/badge/Apache%20Kafka-KRaft-black) ![Docker](https://img.shields.io/badge/Docker-Compose-2496ED)

[Features](#-features) • [Screenshots](#-screenshots) • [Quick Start](#-quick-start) • [Architecture](#-architecture) • [API](#-api-reference) • [Testing](#-testing) • [Roadmap](#-limitations-and-roadmap)

<img width="1756" height="891" alt="Screenshot 2026-12-25 201014" src="https://github.com/user-attachments/assets/aa0afb35-1228-4b06-bd69-99ed80503969" />
<img width="1758" height="890" alt="Screenshot 2026-12-26 214858" src="https://github.com/user-attachments/assets/3c1dd955-467e-42e8-8946-302f60e106e7" />

<img width="1752" height="888" alt="Screenshot 2026-12-26 215011" src="https://github.com/user-attachments/assets/41190e39-f5c3-4227-a713-7b6fe2cf23f4" />
<img width="1752" height="882" alt="Screenshot 2026-12-26 215219" src="https://github.com/user-attachments/assets/3e1a0801-8d5e-4761-9f65-af642ed17a7d" />
<img width="1757" height="885" alt="Screenshot 2026-12-26 215144" src="https://github.com/user-attachments/assets/1c51590a-cfb4-4b0b-9098-db5f8e69b3c3" />

<img width="1752" height="887" alt="Screenshot 2026-12-26 215337" src="https://github.com/user-attachments/assets/2e072077-52b7-4546-97d0-7458b9010d78" />
<img width="1751" height="881" alt="Screenshot 2026-12-26 215354" src="https://github.com/user-attachments/assets/c069f0ea-1d2a-40d9-af06-3f64c82df9b4" />

---

## ✨ Features

| 👨‍🌾 Farmers | 🛒 Buyers |
| :--- | :--- |
| Farm profile | Server-side cart and checkout |
| Create, edit, and deactivate products | Test-mode payment |
| Available and reserved stock | Order list and timeline |
| Incoming orders and status updates | Cancel own orders until shipping |
| Sales summaries and CSV reports | Notifications and account profile |

* **Public access:** product categories, latest listings, search and filters, product details, registration, and login.
* **Account roles:** `FARMER`, `CUSTOMER`, `RETAILER`, `WHOLESALER`

### Order rules
* 🧺 Checkout creates one order per farmer.
* 🏷️ Prices and minimum quantities come from `product-service`, and order lines keep a price snapshot.
* 🔒 Stock is reserved for all items in an order, or none.
* ⏱️ Reservations expire after 15 minutes.
* ↩️ Payment failure, cancellation, and expiry release stock. Cancellation also updates the order timeline.

---

## 📸 Screenshots

### 🌐 Public Pages & Storefront
| Browse by Categories | Latest Produce | Footer |
| :---: | :---: | :---: |
| ![Browse Products by Categories](Screenshots/Browser%20Products%20by%20categories.png) | ![Latest Produce](Screenshots/Latest%20Produce.png) | ![Footer](Screenshots/Footer.png) |

<details>
<summary><b>👨‍🌾 Farmer Workflow (Click to expand)</b></summary>
<br>

| Create Account | Farm Profile | Farm Dashboard |
| :---: | :---: | :---: |
| ![Farmer Create Account](Screenshots/Farmer-Create%20Account.png) | ![Farm Profile](Screenshots/Farm%20Profile.png) | ![Farm Dashboard](Screenshots/Farm%20Dashboard.png) |

| Products List | Add Product | Stock Management |
| :---: | :---: | :---: |
| ![Products](Screenshots/Products.png) | ![Add Product](Screenshots/Add%20Product.png) | ![Stock](Screenshots/Stock.png) |

| Incoming Order Details | Sales Report | Farmer Notifications |
| :---: | :---: | :---: |
| ![Order Details Farmer Dashboard](Screenshots/OrderDeatils-FarmerDashboard.png) | ![Sales Report](Screenshots/Sales%20Report.png) | ![Notifications](Screenshots/Notifications.png) |

</details>

<details>
<summary><b>🛍️ Customer Workflow (Click to expand)</b></summary>
<br>

| Create Account | Customer Home Page | Browse Products |
| :---: | :---: | :---: |
| ![Create Account Customer](Screenshots/create%20Account-customer.png) | ![Customer Home Page](Screenshots/Customer-Home%20Page.png) | ![Customer Browse Products](Screenshots/Customer-Browser%20Products.png) |

| Shopping Cart | Checkout | Payment |
| :---: | :---: | :---: |
| ![Customer Cart](Screenshots/Customer-cart.png) | ![Customer Checkout](Screenshots/Customer-checkout.png) | ![Customer Payment](Screenshots/Customer-Payment.png) |

| Customer Orders | Customer Notifications |
| :---: | :---: |
| ![Customer Orders](Screenshots/Customer-Orders.png) | ![Customer Notification](Screenshots/Customer-Notification.png) |

</details>

<details>
<summary><b>🏪 Retailer Workflow (Click to expand)</b></summary>
<br>

| Create Account | Retailer Home Page | Browse Products |
| :---: | :---: | :---: |
| ![Retailer Create Account](Screenshots/Retailer-Create%20Account.png) | ![Retailer Home Page](Screenshots/Retailer-Home%20Page.png) | ![Retailer Browsing Products](Screenshots/Retailer-Browsing%20products.png) |

| Add to Cart | Retailer Cart | Checkout |
| :---: | :---: | :---: |
| ![Retailer Add to Cart](Screenshots/Reatiler-add%20to%20cart.png) | ![Retailer Cart](Screenshots/Reatiler-cart.png) | ![Retailer Checkout](Screenshots/Retailer-checkout.png) |

| Payment | Order Placed | Orders & Notifications |
| :---: | :---: | :---: |
| ![Retailer Payment](Screenshots/Retailer-Payment.png) | ![Retailer Order Placed](Screenshots/Retailer-Order%20Placed.png) | ![Retailer Orders](Screenshots/Reatiler-Orders.png)<br>![Retailer Notification](Screenshots/Retailer-Notification.png) |

</details>

<details>
<summary><b>🏭 Wholesaler Workflow (Click to expand)</b></summary>
<br>

| Create Account | Sign In | Wholesaler Cart |
| :---: | :---: | :---: |
| ![Wholesaler Create Account](Screenshots/Wholesaler-Create%20Acoount.png) | ![Wholesaler Sign In](Screenshots/Wholesaler-Sign%20IN.png) | ![Wholesaler Cart](Screenshots/Wholesaler-Cart.png) |

| Wholesaler Orders | Wholesaler Notifications |
| :---: | :---: |
| ![Wholesaler Orders](Screenshots/Wholesaler-Orders.png) | ![Wholesaler Notification](Screenshots/Wholesaler-notifcation.png) |

</details>

---

## 🧰 Tech stack

| Layer | Technology |
| :--- | :--- |
| **Frontend** | React, Vite |
| **Backend** | Java 21, Spring (Maven multi-module), Spring Cloud Gateway |
| **Data** | MySQL (one schema per service), Flyway migrations |
| **Messaging** | Apache Kafka (KRaft), database outbox pattern |
| **Security** | JWT, BCrypt, role-based method security |
| **Local infrastructure** | Docker Compose |

---

## 🚀 Quick start

### Prerequisites
Java 21 · Maven · Node.js and npm · Docker Desktop with Compose · Python (only for demo data)

### 1. Configure the environment
Review `.env.example`, then create a private `.env` file in the project root. Git ignores it.

> **Important:** Set `JWT_SECRET` to the same strong, random value for the auth service, the gateway, and all downstream services. Docker Compose reads `.env`, but Spring processes started from a terminal do not load it automatically.

### 2. Start everything (Windows PowerShell)
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\start_app.ps1
```
This starts MySQL, Kafka, all 8 backend services, and the frontend. Then open `http://localhost:5173`.

### 3. Add demo data (optional)
```bash
python scripts/seed_demo.py
```
This adds fictional Andhra Pradesh farmers, listings, stock, and buyer activity through the gateway APIs. Image sources and licenses are in `docs/IMAGE-CREDITS.md`.

### 4. Stop
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\stop_app.ps1
```
Add `-StopDocker` to stop the containers too.

*(🔧 Manual setup, step by step)*

---

## 🧩 Architecture

**Data ownership:** Each service owns its schema and never queries another service's tables. IDs such as `farmer_id`, `product_id`, `buyer_id`, and `order_id` travel through API calls and events, with no cross-schema foreign keys.

### 🔐 Security
* Passwords are hashed with BCrypt.
* The gateway and every service validate the JWT. Services enforce role permissions and check gateway identity headers against the verified token.
* The gateway strips client-supplied `X-User-*` headers before adding authenticated `X-User-Id` and `X-User-Role`.
* Downstream services bind to `127.0.0.1`, leaving the gateway as the browser-facing API.
* CORS is configured for `http://localhost:5173`.
* No production default secret is provided.

### 🔄 Event flow
Order, inventory, and payment write to outbox tables before publishing. Consumers record processed event IDs or notification receipts to ignore repeats.

* **Topics:** `order.created` · `stock.reserved` · `stock.rejected` · `payment.completed` · `payment.failed` · `order.cancelled` · `order.status.changed`
* Events include `eventId` and `orderId`.

**Order statuses:**
`PENDING_STOCK` → `AWAITING_PAYMENT` → `CONFIRMED` → `PACKED` → `SHIPPED` → `DELIVERED`, or `CANCELLED`

---

## 📊 Database design
Tables and foreign keys from the current Flyway migrations:
* **Auth**
* **Farmer**
* **Product**
* **Inventory**
* **Orders**
* **Payments**
* **Notifications**

---

## 📡 API reference
**Base URL:** `http://localhost:8080/api`

`JWT` means the header `Authorization: Bearer <accessToken>`. Only registration, login, and product `GET` routes are public.

### Auth and farmer profile
| Method | Path | Access | Purpose |
| :--- | :--- | :--- | :--- |
| `POST` | `/auth/register` | Public | Create a farmer or buyer account |
| `POST` | `/auth/login` | Public | Get an access token |
| `GET` | `/auth/profile` | JWT | View own profile |
| `PUT` | `/auth/profile` | JWT | Edit name, phone, delivery address |
| `POST` | `/farmers/me` | Farmer | Create farm profile |
| `GET` | `/farmers/me` | Farmer | View farm profile |
| `PUT` | `/farmers/me` | Farmer | Edit profile (account number masked in responses) |

*(Additional endpoints: Products and inventory, Cart and orders, Payments and notifications)*

---

## 🧪 Testing

**Backend**, from `backend`:
```bash
mvn -pl api-gateway,auth-service,farmer-service,product-service,inventory-service,order-service,payment-service,notification-service -am test
```

**Frontend**, from `frontend`:
```bash
npm test
npm run build
```

---

## 🚧 Limitations and roadmap

| Area | Today | Possible future work |
| :--- | :--- | :--- |
| **Payments** | Simulated UPI, card, and net banking with selectable success or failure. No card details stored. | Payment provider integration |
| **Delivery** | Manual status updates by the farmer | Carrier tracking, live location, delivery proof |
| **Images** | Image URLs only | Upload and media storage |
| **Notifications** | In-app only | Email, SMS, push |
| **Kafka** | Single local KRaft broker | Replicated production cluster |
| **Deployment** | Local defaults unless environment variables are supplied | Deployment automation |
