# E-Commerce Backend API

A minimal e-commerce backend system built with Spring Boot and MongoDB that implements a complete purchase workflow from product browsing through payment processing.

## Technology Stack

- **Framework:** Spring Boot 3.2.0
- **Database:** MongoDB
- **Language:** Java 17
- **Build Tool:** Maven
- **Payment:** Mock Payment Service

## Project Structure

```
sb-project/
├── src/main/java/com/ecommerce/backend/
│   ├── config/          # Configuration classes
│   ├── controller/      # REST Controllers
│   ├── dto/             # Data Transfer Objects
│   ├── model/           # MongoDB Entity Models
│   ├── repository/      # MongoDB Repositories
│   └── service/         # Business Logic Services
├── mock-payment-service/    # Separate Mock Payment Service
└── postman/             # Postman Collection
```

## Prerequisites

1. **Java 17** or higher
2. **Maven 3.6+**
3. **MongoDB** running on localhost:27017

## Setup Instructions

### 1. Start MongoDB

Make sure MongoDB is running on your local machine:
```bash
# Using Docker
docker run -d -p 27017:27017 --name mongodb mongo:latest

# Or start your local MongoDB instance
mongod
```

### 2. Run the Mock Payment Service (Port 8081)

```bash
cd mock-payment-service
mvn spring-boot:run
```

### 3. Run the Main E-Commerce Backend (Port 8080)

In a new terminal:
```bash
cd sb-project
mvn spring-boot:run
```

## API Endpoints

### Products API

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/products` | Create a new product |
| GET | `/api/products` | Get all products |
| GET | `/api/products/{id}` | Get product by ID |
| GET | `/api/products/search?name={name}` | Search products by name |

### Cart API

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/cart/add` | Add item to cart |
| GET | `/api/cart/{userId}` | Get user's cart |
| DELETE | `/api/cart/{userId}/clear` | Clear user's cart |

### Orders API

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Create order from cart |
| GET | `/api/orders/{orderId}` | Get order by ID |
| GET | `/api/orders/user/{userId}` | Get user's order history |
| POST | `/api/orders/{orderId}/cancel` | Cancel an order |

### Payments API

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/payments/create` | Initiate payment for order |
| POST | `/api/webhooks/payment` | Payment webhook callback |
| GET | `/api/payments/order/{orderId}` | Get payment by order ID |
| GET | `/api/payments/{paymentId}` | Get payment by ID |

## Database Entities

### User
- `id` (String) - MongoDB ObjectId
- `username` (String) - Unique username
- `email` (String) - Unique email
- `role` (String) - User role

### Product
- `id` (String) - MongoDB ObjectId
- `name` (String) - Product name
- `description` (String) - Product description
- `price` (BigDecimal) - Product price
- `stockQuantity` (Integer) - Available stock

### CartItem
- `id` (String) - MongoDB ObjectId
- `userId` (String) - Reference to user
- `productId` (String) - Reference to product
- `quantity` (Integer) - Quantity in cart

### Order
- `id` (String) - MongoDB ObjectId
- `userId` (String) - Reference to user
- `orderItems` (List) - List of order items
- `totalAmount` (BigDecimal) - Total order amount
- `status` (Enum) - CREATED, PAID, FAILED, CANCELLED
- `createdAt` (DateTime) - Order creation time
- `updatedAt` (DateTime) - Last update time

### OrderItem
- `productId` (String) - Reference to product
- `productName` (String) - Product name at purchase
- `quantity` (Integer) - Quantity ordered
- `priceAtPurchase` (BigDecimal) - Price at purchase time
- `subtotal` (BigDecimal) - Line item subtotal

### Payment
- `id` (String) - MongoDB ObjectId
- `orderId` (String) - Reference to order
- `amount` (BigDecimal) - Payment amount
- `status` (Enum) - PENDING, SUCCESS, FAILED
- `externalPaymentId` (String) - External payment reference
- `createdAt` (DateTime) - Payment initiation time
- `updatedAt` (DateTime) - Last status update time

## Business Logic Flow

### Order Creation Process
1. Validate cart contains items
2. Calculate total from product prices
3. Verify stock availability for all items
4. Create order with CREATED status
5. Generate order line items
6. Decrease product inventory
7. Clear user's cart

### Payment Processing
1. Validate order exists and status is CREATED
2. Create payment record with PENDING status
3. Call mock payment gateway
4. Receive asynchronous webhook callback (3-second delay)
5. Update payment status (SUCCESS/FAILED)
6. Update corresponding order status (PAID/FAILED)

## Sample API Requests

### Create a Product
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop",
    "description": "High-performance laptop",
    "price": 999.99,
    "stockQuantity": 50
  }'
```

### Add Item to Cart
```bash
curl -X POST http://localhost:8080/api/cart/add \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123",
    "productId": "<product-id>",
    "quantity": 2
  }'
```

### Create Order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123"
  }'
```

### Create Payment
```bash
curl -X POST http://localhost:8080/api/payments/create \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "<order-id>"
  }'
```

## Testing

Import the Postman collection from `postman/E-Commerce-API.postman_collection.json` for comprehensive API testing.

## ER Diagram

```
┌─────────────┐       ┌─────────────┐       ┌─────────────┐
│    USER     │       │   PRODUCT   │       │  CART_ITEM  │
├─────────────┤       ├─────────────┤       ├─────────────┤
│ id          │       │ id          │       │ id          │
│ username    │       │ name        │       │ userId      │──┐
│ email       │       │ description │       │ productId   │──│──┐
│ role        │       │ price       │       │ quantity    │  │  │
└─────────────┘       │ stockQty    │       └─────────────┘  │  │
      │               └─────────────┘              ▲         │  │
      │                     │                      │         │  │
      │                     │                      └─────────┘  │
      ▼                     ▼                                   │
┌─────────────┐       ┌─────────────┐                          │
│    ORDER    │       │ ORDER_ITEM  │                          │
├─────────────┤       ├─────────────┤                          │
│ id          │       │ productId   │──────────────────────────┘
│ userId      │◄──────│ productName │
│ orderItems  │       │ quantity    │
│ totalAmount │       │ price       │
│ status      │       │ subtotal    │
│ createdAt   │       └─────────────┘
│ updatedAt   │
└─────────────┘
      │
      ▼
┌─────────────┐
│   PAYMENT   │
├─────────────┤
│ id          │
│ orderId     │
│ amount      │
│ status      │
│ externalId  │
│ createdAt   │
│ updatedAt   │
└─────────────┘

Relationships:
- User (1) ──► Cart Items (N)
- User (1) ──► Orders (N)
- Product (1) ──► Cart Items (N)
- Order (1) ──► Order Items (N)
- Order (1) ──► Payment (1)
```

## Configuration

### Main Application (application.properties)
```properties
server.port=8080
spring.data.mongodb.uri=mongodb://localhost:27017/ecommerce_db
payment.mock.url=http://localhost:8081
payment.webhook.url=http://localhost:8080/api/webhooks/payment
```

### Mock Payment Service
```properties
server.port=8081
```

## Notes

- The mock payment service simulates a 3-second processing delay
- Payment success rate is approximately 80% (configurable)
- Stock is validated before order creation and decremented atomically
- Order cancellation restores product stock
