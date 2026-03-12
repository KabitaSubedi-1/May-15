# Spring Boot E-Commerce Backend

## Project Overview
This project is a full-stack e-commerce backend built with Spring Boot, Spring Security, JWT, Spring Data JPA, and MySQL. It supports authentication, user management, category/product management, cart handling, order placement, payment processing, and admin dashboard/report APIs.

## Requirement Analysis and Plan

### Scope
- Customer flows: registration, login, browse products, manage cart, place order, process payment, view own orders.
- Admin flows: manage users, categories, products, orders, and reporting APIs.

### Roles
- `ADMIN`
- `CUSTOMER`

### Functional Requirements
- JWT-based authentication and BCrypt password storage.
- Role-based access for admin and customer features.
- One cart per user.
- Product search, filter, and pagination.
- Stock validation and stock reduction during checkout.
- Order and payment lifecycle handling.
- Admin dashboard and report aggregation.

### Non-Functional Requirements
- Layered architecture.
- DTO-based request/response handling.
- Validation and centralized exception handling.
- MySQL-compatible JPA mappings.
- Beginner-friendly structure with production-style organization.

### Use-Case Summary
- Customer registers and logs in.
- Customer browses categories/products and adds items to cart.
- Customer places an order from cart and completes payment.
- Admin manages users/catalog and tracks reports.

## ER Diagram
```text
User (id, role, email, password, profile...)
  1 ---- 1 Cart (id, totalAmount)
  1 ---- M Order (id, orderNumber, status, totalAmount, shippingAddress, orderedAt)

Category (id, name, description)
  1 ---- M Product (id, sku, name, price, stockQuantity, active, category_id)

Cart
  1 ---- M CartItem (id, quantity, unitPrice, totalPrice, cart_id, product_id)

Order
  1 ---- M OrderItem (id, productName, quantity, unitPrice, totalPrice, order_id, product_id)
  1 ---- 1 Payment (id, paymentReference, method, status, amount, order_id)
```

## Entity Relationships
- One `Category` has many `Product` entities.
- One `User` has one `Cart`.
- One `Cart` has many `CartItem` entities.
- One `User` has many `Order` entities.
- One `Order` has many `OrderItem` entities.
- One `Order` has one `Payment`.

## Tech Stack
- Java 17
- Spring Boot 3.3
- Spring Security + JWT
- Spring Data JPA / Hibernate
- MySQL 8
- Maven
- Lombok

## Project Structure
```text
src/main/java/com/example/ecommerce
├── config
├── controller
├── dto
│   ├── admin
│   ├── auth
│   ├── cart
│   ├── category
│   ├── order
│   ├── payment
│   ├── product
│   └── user
├── entity
│   └── enums
├── exception
├── repository
├── security
├── service
│   └── impl
├── util
└── EcommerceApplication.java
```

## Setup Steps
1. Create a MySQL database or allow auto-creation with the configured URL.
2. Update `src/main/resources/application.properties` with your MySQL username, password, and JWT secret.
3. Run:

```bash
mvn spring-boot:run
```

4. The API will start on `http://localhost:8080`.

## Sample Configuration
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
spring.jpa.hibernate.ddl-auto=update
app.jwt.secret=change-this-secret-key-to-a-long-random-value-change-this-secret
app.jwt.expiration=86400000
app.seed-data=true
```

## Seed Data
When `app.seed-data=true`, the app creates:
- Admin user: `admin@example.com` / `Admin@123`
- Customer user: `customer@example.com` / `Customer@123`
- Sample categories and products

## API List

### Auth APIs
- `POST /api/auth/register`
- `POST /api/auth/login`

### User APIs
- `GET /api/users`
- `GET /api/users/{id}`
- `PUT /api/users/{id}`
- `DELETE /api/users/{id}`

### Category APIs
- `POST /api/categories`
- `GET /api/categories`
- `GET /api/categories/{id}`
- `PUT /api/categories/{id}`
- `DELETE /api/categories/{id}`

### Product APIs
- `POST /api/products`
- `GET /api/products`
- `GET /api/products/{id}`
- `PUT /api/products/{id}`
- `DELETE /api/products/{id}`
- `GET /api/products/category/{categoryId}`
- `GET /api/products/search?keyword=`

### Cart APIs
- `POST /api/cart/add`
- `GET /api/cart/{userId}`
- `PUT /api/cart/update/{cartItemId}`
- `DELETE /api/cart/remove/{cartItemId}`

### Order APIs
- `POST /api/orders/place`
- `GET /api/orders/user/{userId}`
- `GET /api/orders`
- `PUT /api/orders/{orderId}/status`

### Payment APIs
- `POST /api/payments/process`
- `GET /api/payments/{orderId}`

### Admin APIs
- `GET /api/admin/dashboard`
- `GET /api/admin/sales-report`
- `GET /api/admin/orders-report`

## Sample Requests

### Register
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "password": "Password@123",
  "phone": "1234567890",
  "address": "123 Main Street"
}
```

### Login
```json
{
  "email": "admin@example.com",
  "password": "Admin@123"
}
```

### Add Category
```json
{
  "name": "Books",
  "description": "Books and study materials"
}
```

### Add Product
```json
{
  "sku": "BOOK-3001",
  "name": "Spring Boot Guide",
  "description": "Backend development guide",
  "price": 39.99,
  "stockQuantity": 25,
  "imageUrl": "https://example.com/book.png",
  "active": true,
  "categoryId": 1
}
```

### Add To Cart
```json
{
  "userId": 2,
  "productId": 1,
  "quantity": 2
}
```

### Place Order
```json
{
  "userId": 2,
  "shippingAddress": "123 Main Street, New York, NY",
  "notes": "Deliver in the evening",
  "paymentMethod": "CARD"
}
```

### Process Payment
```json
{
  "orderId": 1,
  "paymentMethod": "CARD",
  "transactionId": "TXN-123456789"
}
```

## Testing With cURL

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"Admin@123"}'
```

### Create Category
```bash
curl -X POST http://localhost:8080/api/categories \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Books","description":"Books and study materials"}'
```

### Browse Products
```bash
curl "http://localhost:8080/api/products?page=0&size=5&keyword=laptop"
```

## Database Design Summary
- `users` stores account and role data.
- `category` stores product group metadata.
- `product` stores SKU, price, stock, and category foreign key.
- `cart` stores one cart per user.
- `cart_item` stores cart line items linked to product and cart.
- `orders` stores checkout snapshots and order status.
- `order_item` stores ordered product snapshots.
- `payment` stores payment status and references.

## Future Improvements
- Swagger / OpenAPI documentation.
- Refresh tokens and logout token blacklisting.
- Inventory reservation and cancellation restocking.
- Coupon, wishlist, review, and shipping modules.
- Payment gateway integration.
- Integration and unit tests.

## Completion Checklist
- [x] Requirement analysis and implementation plan
- [x] ER diagram and relationship explanation
- [x] Spring Boot project structure
- [x] MySQL configuration
- [x] Entity classes and repositories
- [x] Services and controllers
- [x] JWT security with role-based access
- [x] Sample seed data
- [x] Sample request payloads
- [x] README documentation

## Next Steps
1. Add Swagger/OpenAPI for interactive API testing.
2. Add integration tests with Testcontainers MySQL.
3. Add payment gateway and order cancellation/refund flows.
