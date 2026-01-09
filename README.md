# E-commerce API with Authentication

A complete REST API for e-commerce with JWT authentication, product catalog, shopping cart, and order management.

## Features

- 🔐 **JWT Authentication** (Register, Login, Refresh Token)
- 👤 **User Profile Management** (Profile, Addresses)
- 📦 **Product Catalog** (Listing, Filtering, Search, Pagination)
- 🛒 **Shopping Cart** (Add, Update, Remove, Coupon)
- 📋 **Order Management** (Create, Track, Cancel)
- 💳 **Payment Processing** (Process, Refund)
- 💾 **JSON File Persistence** (Orders persist across restarts)

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.1**
- **Maven**
- **JWT (io.jsonwebtoken:jjwt)**
- **JUnit 5** for testing

## Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# Application runs on http://localhost:8080
```

### Run Tests

```bash
# Run unit tests only (default)
mvn test

# Run integration tests only
mvn verify -P integration-tests

# Run all tests
mvn verify -P all-tests
```

## Data Persistence

### User Persistence
User accounts are automatically saved to a JSON file (`users-data.json`) in the project root directory. This ensures:
- ✅ Users persist across application restarts
- ✅ No need to re-register after restart
- ✅ No database setup required for testing
- ✅ Human-readable JSON format

### Order Persistence
Orders are automatically saved to a JSON file (`orders-data.json`) in the project root directory. This ensures:
- ✅ Orders persist across application restarts
- ✅ No database setup required for testing
- ✅ Human-readable JSON format for easy inspection
- ✅ Automatic loading on startup

Both JSON files are created automatically and are excluded from version control via `.gitignore`.

## API Endpoints

### Authentication

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login with credentials |
| POST | `/api/auth/refresh` | Refresh access token |
| POST | `/api/auth/logout` | Logout (requires auth) |

### User Profile

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users/me` | Get current user profile (requires auth) |
| PUT | `/api/users/me` | Update profile (requires auth) |
| POST | `/api/users/me/addresses` | Add address (requires auth) |
| PUT | `/api/users/me/addresses/{id}` | Update address (requires auth) |
| DELETE | `/api/users/me/addresses/{id}` | Delete address (requires auth) |

### Products

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products` | List products (with filters) |
| GET | `/api/products/{id}` | Get product details |
| GET | `/api/products/categories` | List categories |
| GET | `/api/products/featured` | Get featured products |
| GET | `/api/products/deals` | Get products on sale |

### Shopping Cart

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/cart` | Get cart (requires auth) |
| POST | `/api/cart/items` | Add item to cart (requires auth) |
| PUT | `/api/cart/items/{id}` | Update cart item (requires auth) |
| DELETE | `/api/cart/items/{id}` | Remove item from cart (requires auth) |
| DELETE | `/api/cart` | Clear cart (requires auth) |
| POST | `/api/cart/apply-coupon` | Apply coupon code (requires auth) |

### Orders

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Create order (requires auth) |
| GET | `/api/orders` | List user orders (requires auth) |
| GET | `/api/orders/{id}` | Get order details (requires auth) |
| GET | `/api/orders/{id}/status` | Get order status (requires auth) |
| POST | `/api/orders/{id}/cancel` | Cancel order (requires auth) |
| GET | `/api/orders/{id}/track` | Track order (requires auth) |

### Payments

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/payments/process` | Process payment (requires auth) |
| GET | `/api/payments/{id}` | Get payment details (requires auth) |
| POST | `/api/payments/{id}/refund` | Refund payment (requires auth) |

## Example API Calls

### Register User

```bash
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "SecurePass123!",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890"
}
```

### Login

```bash
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "john@example.com",
  "password": "SecurePass123!"
}
```

Example Response:
```json
{
  "email": "john@example.com",
  "accessToken": "access_token_1_1767968765473",
  "refreshToken": "refresh_token_1_1767968765474",
  "expiresIn": 3600,
  "roles": ["ROLE_USER"]
}
```

### Get Products

```bash
GET http://localhost:8080/api/products?category=Electronics&minPrice=100&maxPrice=2000&page=0&size=20
```

### Add to Cart (requires authentication)

```bash
POST http://localhost:8080/api/cart/items
Authorization: Bearer <your-access-token>
Content-Type: application/json

{
  "productId": 1,
  "quantity": 2
}
```

### Create Order (requires authentication)

```bash
POST http://localhost:8080/api/orders
Authorization: Bearer <your-access-token>
Content-Type: application/json

{
  "shippingAddressId": 1,
  "billingAddressId": 1,
  "paymentMethod": "CREDIT_CARD",
  "couponCode": "SAVE20"
}
```

### Get Order Status (requires authentication)

```bash
GET http://localhost:8080/api/orders/{orderId}/status
Authorization: Bearer <your-access-token>
```

Example Response:
```json
{
  "orderId": 1,
  "orderNumber": "ORD-2026-000001",
  "status": "PENDING",
  "paymentStatus": "PENDING",
  "createdAt": "2026-01-09T19:45:47.9258835",
  "estimatedDelivery": "2026-01-12T19:45:47.9258835",
  "trackingInfo": "Order received and is being processed"
}
```

## Testing with UnifiedMCPServer

This API is designed to work with the UnifiedMCPServer JUnit test generator:

```bash
# 1. Start the API
mvn spring-boot:run

# 2. Use UnifiedMCPServer testAPI tool to call any endpoint
# Example: POST http://localhost:8080/api/auth/login

# 3. Use generateAPIJUnitTest tool to generate unit tests
# Generated tests will be placed in src/test/java/.../unit/controller/

# 4. Run generated tests
mvn test
```

## Project Structure

```
EcommServices/
├── src/
│   ├── main/
│   │   ├── java/com/ecommerce/api/
│   │   │   ├── EcommerceApiApplication.java
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── UserController.java
│   │   │   │   ├── ProductController.java
│   │   │   │   ├── CartController.java
│   │   │   │   ├── OrderController.java
│   │   │   │   └── PaymentController.java
│   │   │   ├── service/
│   │   │   │   ├── AuthService.java
│   │   │   │   ├── UserService.java
│   │   │   │   ├── ProductService.java
│   │   │   │   ├── CartService.java
│   │   │   │   ├── OrderService.java
│   │   │   │   └── PaymentService.java
│   │   │   ├── dto/
│   │   │   │   ├── auth/
│   │   │   │   ├── user/
│   │   │   │   ├── product/
│   │   │   │   ├── cart/
│   │   │   │   ├── order/
│   │   │   │   └── payment/
│   │   │   ├── model/
│   │   │   ├── security/
│   │   │   └── config/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/ecommerce/api/
│           └── unit/
│               └── controller/
│                   └── (Generated tests go here)
├── pom.xml
└── README.md
```

## License

MIT License
