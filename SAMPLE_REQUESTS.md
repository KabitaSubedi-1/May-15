# API Test Instructions

## 1. Login as Admin
`POST /api/auth/login`

```json
{
  "email": "admin@example.com",
  "password": "Admin@123"
}
```

Copy the JWT token from the response and send it in:

```text
Authorization: Bearer <JWT_TOKEN>
```

## 2. Create Category
`POST /api/categories`

```json
{
  "name": "Home Appliances",
  "description": "Daily household products"
}
```

## 3. Create Product
`POST /api/products`

```json
{
  "sku": "HOME-4001",
  "name": "Air Purifier",
  "description": "HEPA filter purifier",
  "price": 249.99,
  "stockQuantity": 12,
  "imageUrl": "https://example.com/air-purifier.png",
  "active": true,
  "categoryId": 1
}
```

## 4. Login as Customer
`POST /api/auth/login`

```json
{
  "email": "customer@example.com",
  "password": "Customer@123"
}
```

## 5. Add Item to Cart
`POST /api/cart/add`

```json
{
  "userId": 2,
  "productId": 1,
  "quantity": 1
}
```

## 6. View Cart
`GET /api/cart/2`

## 7. Place Order
`POST /api/orders/place`

```json
{
  "userId": 2,
  "shippingAddress": "456 Market Street, Boston, MA",
  "notes": "Call before delivery",
  "paymentMethod": "CARD"
}
```

## 8. Process Payment
`POST /api/payments/process`

```json
{
  "orderId": 1,
  "paymentMethod": "CARD",
  "transactionId": "TXN-987654321"
}
```

## 9. Admin Reports
- `GET /api/admin/dashboard`
- `GET /api/admin/sales-report`
- `GET /api/admin/orders-report`

## Expected Flow
1. Register or log in.
2. Browse product and category APIs.
3. Add products to cart.
4. Place order from cart.
5. Process payment.
6. Review admin reports as admin.
