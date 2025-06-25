# EShop Backend API Documentation

## Base URL
```
http://localhost:8080/api
```

## Authentication

All authenticated endpoints require a JWT token in the Authorization header:
```
Authorization: Bearer <jwt_token>
```

### Login
```http
POST /auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "email": "user@example.com",
    "fullName": "John Doe",
    "role": "CUSTOMER"
  }
}
```

### Register
```http
POST /auth/register
Content-Type: application/json

{
  "name": "John Doe",
  "email": "user@example.com",
  "password": "password123",
  "role": "CUSTOMER"
}
```

## Products API

### Get All Products
```http
GET /products
```

**Query Parameters:**
- `category` - Filter by category
- `minPrice` - Minimum price filter
- `maxPrice` - Maximum price filter
- `query` - Search query

### Get Product Details
```http
GET /products/{id}
```

### Search Products
```http
GET /products/search?query=apple&category=fruit
```

## Orders API

### Create Order
```http
POST /orders
Authorization: Bearer <token>
Content-Type: application/json

{
  "cartId": 1,
  "addressId": 123,
  "paymentMethod": "cash"
}
```

### Get User Orders
```http
GET /orders/user/{userId}
Authorization: Bearer <token>
```

### Update Order Status
```http
PUT /orders/{id}/status
Authorization: Bearer <token>
Content-Type: application/json

{
  "status": "CONFIRMED"
}
```

## Stores API

### Get All Stores
```http
GET /stores
```

**Query Parameters:**
- `category` - Filter by category
- `latitude` - User latitude for distance calculation
- `longitude` - User longitude for distance calculation

### Get Store Products
```http
GET /stores/{id}/products
```

## Cart API

### Get Cart
```http
GET /cart
Authorization: Bearer <token>
```

### Add to Cart
```http
POST /cart/items
Authorization: Bearer <token>
Content-Type: application/json

{
  "productId": 1,
  "quantity": 2
}
```

## User Roles

- **CUSTOMER**: Can browse, order, and review
- **STORE_OWNER**: Can manage store and products
- **DRIVER**: Can accept and deliver orders

## Error Responses

All errors follow this format:
```json
{
  "message": "Error description",
  "status": 400
}
```

## Rate Limiting

- 100 requests per minute for authenticated users
- 10 requests per minute for unauthenticated users

## Data Formats

- All dates in ISO 8601 format
- Currency in USD with 2 decimal places
- Coordinates in decimal degrees