# EShop Backend API

A robust REST API for the EShop e-commerce platform built with Kotlin and Spring Boot.

## 🚀 Features

- **JWT Authentication** - Secure token-based authentication
- **Multi-Role Support** - Customer, Store Owner, and Driver roles
- **Product Management** - Complete CRUD operations for products
- **Order Processing** - Full order lifecycle management
- **Store Management** - Store profile and inventory management
- **Review System** - Customer reviews and ratings
- **Cart Management** - Shopping cart functionality
- **PostgreSQL Database** - Optimized data persistence

## 🛠️ Technology Stack

- **Kotlin** - Primary programming language
- **Spring Boot 3.x** - Framework
- **Spring Security** - Authentication & authorization
- **PostgreSQL** - Database
- **JWT** - Token authentication
- **Gradle** - Build tool
- **Spring Data JPA** - ORM

## 📋 Prerequisites

- Java 21 or higher
- PostgreSQL 12+
- Gradle 8.x

## 🚀 Quick Start

1. **Clone the repository**
   ```bash
   git clone https://github.com/MFAIZAN20/eshop-backend.git
   cd eshop-backend
   ```

2. **Configure Database**
   - Create PostgreSQL database: `eshop`
   - Update `src/main/resources/application.properties`

3. **Run the Application**
   ```bash
   ./gradlew bootRun
   ```

   API will be available at `http://localhost:8080`

## 📚 API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration

### Products
- `GET /api/products` - List products
- `GET /api/products/{id}` - Get product details
- `GET /api/products/search` - Search products

### Orders
- `POST /api/orders` - Create order
- `GET /api/orders/user/{userId}` - Get user orders
- `PUT /api/orders/{id}/status` - Update order status

### Stores
- `GET /api/stores` - List stores
- `GET /api/stores/{id}/products` - Get store products

## 🔐 Security

- JWT tokens required for authenticated endpoints
- Role-based access control
- Password encryption with BCrypt

## 🗄️ Database Schema

Key tables:
- `users` - User accounts and authentication
- `stores` - Store information and owners
- `products` - Product catalog
- `orders` - Order management
- `order_items` - Order line items
- `carts` - Shopping cart data

## 🧪 Testing

```bash
./gradlew test
```

## 📝 API Documentation

Detailed API documentation available at `/swagger-ui.html` when running locally.

## 🤝 Contributing

1. Fork the repository
2. Create feature branch
3. Commit changes
4. Push to branch
5. Open Pull Request

## 📄 License

MIT License - see LICENSE file for details.