# E-Commerce Backend Requirement Analysis

## Project Scope
Build a secure Spring Boot backend for an e-commerce application where customers browse products, manage carts, place orders, and complete payments while admins manage catalog, users, orders, and reporting.

## User Roles
- `ADMIN`: manages users, categories, products, orders, payments overview, and dashboard reports.
- `CUSTOMER`: registers, logs in, browses products, manages cart, places orders, and views payments/orders.

## Core Features

### Customer Features
- Register and log in with JWT authentication.
- Browse products with pagination, category filter, and keyword search.
- View categories and product details.
- Add items to cart, update quantities, remove items.
- Place orders from cart.
- Process payments for placed orders.
- View own orders and payment details.

### Admin Features
- Manage users.
- Create, update, list, and delete categories.
- Create, update, list, and delete products.
- View all orders and update order status.
- View dashboard metrics and sales reports.

## Functional Requirements
- The system shall authenticate users and issue JWT tokens.
- The system shall store user roles and restrict endpoints by role.
- The system shall maintain one cart per user.
- The system shall prevent stock from dropping below zero.
- The system shall reduce stock when an order is successfully placed.
- The system shall persist order items as a snapshot of product data at checkout time.
- The system shall support pagination and search for products.
- The system shall provide admin dashboard and report APIs.

## Non-Functional Requirements
- Layered architecture with separation of controller, service, repository, and DTO concerns.
- Input validation on external requests.
- Centralized exception handling with clean JSON error responses.
- MySQL-compatible schema with proper foreign keys.
- BCrypt password hashing.
- Code should be beginner-friendly, readable, and extensible.

## Use-Case Summary
- Customer registers, logs in, receives JWT, browses products, adds items to cart, places an order, and makes a payment.
- Admin logs in, manages categories/products, reviews users/orders, updates order status, and checks reports.

## ER Diagram
```text
User (1) -------- (1) Cart
User (1) -------- (M) Order
Category (1) ---- (M) Product
Cart (1) -------- (M) CartItem
Product (1) ----- (M) CartItem
Order (1) ------- (M) OrderItem
Product (1) ----- (M) OrderItem
Order (1) ------- (1) Payment
```

## Entity Relationship Notes
- One `Category` has many `Product` records.
- One `User` owns exactly one `Cart`.
- One `Cart` contains many `CartItem` records.
- One `User` can place many `Order` records.
- One `Order` contains many `OrderItem` records.
- One `Order` has one `Payment`.
- `OrderItem` stores product name and price snapshots to preserve historical accuracy.

## Clean Architecture
```text
controller -> service -> repository -> database
           -> dto
config / security / exception / util support all layers
```

## Initial Project Structure
```text
src/main/java/com/example/ecommerce
├── config
├── controller
├── dto
├── entity
├── exception
├── repository
├── security
├── service
├── util
└── EcommerceApplication.java
```
