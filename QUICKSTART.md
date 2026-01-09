# 🚀 Quick Start Guide - E-commerce API

## Prerequisites
- Java 17 or higher
- Maven 3.6+

## Build and Run

### 1. Navigate to project directory
```bash
cd EcommServices
```

### 2. Build the project
```bash
mvn clean install
```

### 3. Run the application
```bash
mvn spring-boot:run
```

The API will start on **http://localhost:8080**

## Test the API

### Option 1: Using UnifiedMCPServer (Recommended)

Once the API is running, use the UnifiedMCPServer tools:

```
# 1. Register a new user
testAPI tool:
  POST http://localhost:8080/api/auth/register
  Body: {
    "username": "johndoe",
    "email": "john@example.com",
    "password": "SecurePass123!",
    "firstName": "John",
    "lastName": "Doe",
    "phone": "+1234567890"
  }

# 2. Generate JUnit test for registration
generateAPIJUnitTest tool:
  testName: "AuthControllerTest"
  packageName: "com.ecommerce.api.unit.controller"

# 3. Login
testAPI tool:
  POST http://localhost:8080/api/auth/login
  Body: {
    "email": "john@example.com",
    "password": "SecurePass123!"
  }
  
# Copy the accessToken from response

# 4. Get products
testAPI tool:
  GET http://localhost:8080/api/products?category=Electronics&page=0&size=10

# 5. Add to cart (use token from login)
testAPI tool:
  POST http://localhost:8080/api/cart/items
  Headers: Authorization: Bearer access_token_1_<timestamp>
  Body: {
    "productId": 1,
    "quantity": 2
  }

# 6. Create order
testAPI tool:
  POST http://localhost:8080/api/orders
  Headers: Authorization: Bearer access_token_1_<timestamp>
  Body: {
    "shippingAddressId": 1,
    "billingAddressId": 1,
    "paymentMethod": "CREDIT_CARD",
    "couponCode": "SAVE20"
  }
```

### Option 2: Using curl

```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "email": "john@example.com",
    "password": "SecurePass123!",
    "firstName": "John",
    "lastName": "Doe",
    "phone": "+1234567890"
  }'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "SecurePass123!"
  }'

# Get products (no auth required)
curl http://localhost:8080/api/products

# Get single product
curl http://localhost:8080/api/products/1

# Add to cart (requires auth)
curl -X POST http://localhost:8080/api/cart/items \
  -H "Authorization: Bearer <your-access-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1,
    "quantity": 2
  }'
```

## Run Tests

```bash
# Run unit tests
mvn test

# Run all tests
mvn verify -P all-tests
```

## API Endpoints Summary

### Authentication (No auth required)
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login
- `POST /api/auth/refresh` - Refresh token

### Products (No auth required)
- `GET /api/products` - List products with filters
- `GET /api/products/{id}` - Get product details
- `GET /api/products/categories` - List categories
- `GET /api/products/featured` - Featured products
- `GET /api/products/deals` - Products on sale

### Cart (Requires Authorization header)
- `GET /api/cart` - Get cart
- `POST /api/cart/items` - Add item
- `PUT /api/cart/items/{id}` - Update item
- `DELETE /api/cart/items/{id}` - Remove item
- `DELETE /api/cart` - Clear cart

### Orders (Requires Authorization header)
- `POST /api/orders` - Create order
- `GET /api/orders` - List user orders
- `GET /api/orders/{id}` - Get order details

## Sample Data

The API comes pre-loaded with **50 sample products** including:
- MacBook Pro 14 (Electronics) - $1,799.99
- AirPods Pro (Electronics) - $249.99
- And 48 more products across categories

## Next Steps

1. **Generate Unit Tests**: Use the `generateAPIJUnitTest` tool to create tests
2. **Test Authentication Flow**: Register → Login → Access protected endpoints
3. **Test Shopping Flow**: Browse products → Add to cart → Create order
4. **Explore Filtering**: Try different query parameters on `/api/products`

## Troubleshooting

### Port Already in Use
```bash
# Change port in application.properties
server.port=8081
```

### Build Errors
```bash
# Clean and rebuild
mvn clean install -U
```

### Tests Failing
```bash
# Run tests with debug output
mvn test -X
```

---

**Happy Testing! 🎉**
