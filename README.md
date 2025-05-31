# 🍔 Food Delivery Platform — Intelligent Location-Aware Delivery System



A full-stack, enterprise-grade food delivery application featuring **three distinct user portals** (Customer, Restaurant Partner, Delivery Rider), built with a heavy emphasis on **geo-spatial querying**, **Machine Learning-driven logistics**, and **Content-Based Recommendation engines**.

---

## ✨ Key Differentiators

Unlike standard CRUD applications, this system introduces complex, real-world business logic:
- **Geo-Spatial Intelligence:** Uses PostgreSQL's `earthdistance` extension and GiST indexing to calculate great-circle distances natively in the database, restricting users to viewing and ordering from restaurants strictly within a 10km radius.
- **Smart ML Rider Assignment:** A Python-based FastAPI microservice running a Logistic Regression model evaluates all available riders across 4 features (proximity, acceptance history, delivery speed, and workload freshness) to recommend the optimal rider for every order.
- **Auto-Cascading Rejections:** A Spring Boot Scheduled task monitors order assignment timeouts (90 seconds). If a rider ignores an assignment, it auto-cascades to the next best rider determined by the ML model.
- **Taste Twin Recommendations:** A custom content-based filtering engine that calculates the Euclidean distance between a user's historical taste profile (spiciness, sweetness, savoriness) and nearby un-ordered food items to provide hyper-personalized recommendations.

---

## 🎯 Features by User Role

### 👤 Customer App
- Location-based restaurant discovery
- Real-time cart management (enforcing single-restaurant ordering constraints)
- Secure JWT-based authentication
- Taste Twin personalized recommendations
- Live order tracking and order history

### 👨‍🍳 Restaurant Partner Dashboard
- Menu management with Cloudinary CDN image uploads
- Real-time kitchen order management (Pending → Preparing → Ready)
- Auto-triggering of rider assignment once food is marked "Ready"
- Daily revenue and order volume analytics
- Store online/offline toggle

### 🛵 Delivery Rider App
- Dedicated assignment dashboard
- Real-time GPS location updating
- Order acceptance/rejection flow
- Delivery history and performance tracking

---

## 🏗️ Technical Architecture

### 1. Frontend (React + Vite)
Built with React Router for complex layout management, isolating Customer, Partner, and Delivery interfaces while sharing core UI components.

### 2. Backend API (Java Spring Boot 4)
Handles the core business logic, JWT authentication, cart validation, order transactions, and inter-service HTTP calls to the ML microservice. Uses `JdbcTemplate` for complex spatial SQL queries that ORMs struggle to optimize.

### 3. ML Microservice (Python FastAPI)
A stateless, lightning-fast inference service. It loads a pre-trained `scikit-learn` pipeline (`model.pkl`) to evaluate Rider Candidates in real-time, returning probability scores (0.0 to 1.0) and the recommended `best_delivery_id`.

### 4. Database (PostgreSQL)
A highly normalized relational database enforcing referential integrity with cascading deletes.

---

## 🛠️ Tech Stack
- **Frontend:** React.js, Vite, React Router DOM, Vanilla CSS
- **Backend:** Java 17, Spring Boot 4, Spring Security, JWT, JdbcTemplate
- **Database:** PostgreSQL (with `earthdistance` and `cube` extensions)
- **Machine Learning:** Python, FastAPI, Pandas, scikit-learn, joblib
- **Cloud/Storage:** Cloudinary (for image hosting)

---

## 📸 Sample Photos

![](./screenshots/6.png)

![](./screenshots/5.png)

![](./screenshots/4.png)

![](./screenshots/3.png)

![](./screenshots/2.png)

![](./screenshots/1.png)

