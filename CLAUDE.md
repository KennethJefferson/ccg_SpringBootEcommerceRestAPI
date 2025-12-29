# Project_SpringBootEcommerceRestAPI - Claude Code Instructions

## Project Overview

This is a complete Spring Boot REST API for an e-commerce store, built following the "Code With Mosh - Spring Boot: Mastering REST API Development" course (104 lessons).

**Course Source**: Code With Mosh - Spring Boot Mastering Rest API Development
**Generated**: December 2024
**Chunks**: 13 total (this is chunk 13/13 - FINAL)

## Technology Stack

- **Framework**: Spring Boot 3.x
- **Security**: Spring Security 6.x with JWT (JSON Web Tokens)
- **Database**: MySQL with Flyway migrations
- **ORM**: Spring Data JPA with Hibernate
- **Mapping**: MapStruct for DTO mapping
- **Payments**: Stripe API integration
- **Documentation**: Swagger/OpenAPI 3.0
- **Build**: Maven
- **Utilities**: Lombok

## Project Structure

```
src/main/java/com/store/api/
├── admin/                 # Admin security rules
├── auth/                  # Authentication security rules
├── carts/                 # Cart security rules
├── common/                # Shared interfaces (SecurityRules)
├── config/                # Configuration classes
│   ├── JwtConfig.java
│   └── SecurityConfig.java
├── controllers/           # REST controllers
│   ├── AdminController.java
│   ├── AuthController.java
│   ├── CartController.java
│   ├── CheckoutController.java
│   ├── GlobalExceptionHandler.java
│   ├── HomeController.java
│   ├── OrderController.java
│   ├── ProductController.java
│   └── UserController.java
├── dtos/                  # Data Transfer Objects
├── entities/              # JPA entities
├── exceptions/            # Custom exceptions
├── filters/               # Security filters
│   ├── JwtAuthenticationFilter.java
│   └── LoggingFilter.java
├── mappers/               # MapStruct mappers
├── payments/              # Stripe integration
│   ├── CheckoutController.java
│   ├── CheckoutService.java
│   ├── PaymentGateway.java (interface)
│   ├── PaymentSecurityRules.java
│   ├── StripeConfig.java
│   └── StripePaymentGateway.java
├── products/              # Product security rules
├── repositories/          # Spring Data repositories
├── services/              # Business logic
├── users/                 # User security rules
└── validation/            # Custom validators
```

## Key Architectural Patterns

### 1. Database-First Workflow with Flyway
- Schema defined in SQL migrations (`src/main/resources/db/migration/`)
- Entities generated to match database schema
- Flyway runs migrations automatically on startup

### 2. Aggregate Root Pattern
- **Cart** and **Order** are aggregate roots
- Children (CartItem, OrderItem) modified through parent
- Prevents orphaned records and maintains consistency

### 3. Information Expert Principle
- Domain logic in entities (`getTotalPrice()`, `addItem()`, `clear()`)
- Entities own behavior related to their data

### 4. Modular Security Rules (Lesson 102)
- Each feature package implements `SecurityRules` interface
- SecurityConfig auto-discovers and applies all rules
- Easy to add/modify security per feature

### 5. Payment Gateway Abstraction (Lesson 86)
- `PaymentGateway` interface decouples from Stripe
- `StripePaymentGateway` contains all Stripe-specific code
- Easy to swap payment providers

## Database Migrations

| Version | Description |
|---------|-------------|
| V1 | Create initial tables (users, profiles, addresses, categories, products) |
| V2 | Create cart tables (carts, cart_items) |
| V3 | Add role to users (ADMIN/USER) |
| V4 | Add order tables (orders, order_items) |
| V5 | Populate database with seed data |

## API Endpoints

### Public Endpoints
- `GET /products/**` - Browse products
- `POST /users` - Register new user
- `POST /auth/login` - Login
- `POST /auth/refresh` - Refresh token
- `ALL /carts/**` - Shopping cart operations
- `POST /checkout/webhook` - Stripe webhook
- `GET /swagger-ui/**` - API documentation

### Authenticated Endpoints
- `GET/PUT/DELETE /users/{id}` - User profile management
- `POST /checkout` - Create checkout session
- `GET /orders/**` - View orders

### Admin Only Endpoints
- `POST/PUT/DELETE /products/**` - Manage products
- `/admin/**` - Admin dashboard

## Environment Variables

```env
# Database
DB_URL=jdbc:mysql://localhost:3306/store_db
DB_USERNAME=root
DB_PASSWORD=your_password

# JWT
JWT_SECRET=your-256-bit-secret-key
JWT_EXPIRATION=86400000

# Stripe
STRIPE_SECRET_KEY=sk_test_...
STRIPE_WEBHOOK_SECRET=whsec_...

# Application
WEBSITE_URL=http://localhost:8080
SPRING_PROFILES_ACTIVE=dev
```

## Testing

### Test Users (from V5 migration)
- **Admin**: admin@store.com / admin123
- **User**: user@store.com / user123

### Test Cards (Stripe)
- Success: `4242 4242 4242 4242`
- Decline: `4000 0000 0000 0002`
- 3D Secure: `4000 0025 0000 3155`

## Running Locally

```bash
# Start MySQL
docker run -d -p 3306:3306 -e MYSQL_ROOT_PASSWORD=password -e MYSQL_DATABASE=store_db mysql:8

# Set environment variables (see .env.example)
cp .env.example .env
# Edit .env with your values

# Run the application
./mvnw spring-boot:run

# Access Swagger UI
open http://localhost:8080/swagger-ui.html
```

## Deployment (Railway)

1. Push code to GitHub
2. Create Railway project
3. Add MySQL service
4. Set environment variables
5. Deploy automatically on push

## Key Lessons Referenced

- **Lesson 100**: Populating the Database (ChatGPT for seed data)
- **Lesson 101**: Revisiting Security Rules (Products endpoint)
- **Lesson 102**: Modularizing Security Rules (SecurityRules interface)
- **Lesson 103**: Registering Webhook with Stripe (PaymentIntent metadata fix)
- **Lesson 104**: Course Completion

## Common Issues & Solutions

### Webhook Metadata Issue (Lesson 103)
**Problem**: Order ID not found in webhook events
**Cause**: Metadata was added to session instead of PaymentIntent
**Solution**: Use `setPaymentIntentData()` instead of `putMetadata()` on session

### Swagger UI 401 (Lesson 101)
**Problem**: Lost access to Swagger after adding security
**Solution**: Add explicit permitAll() rules for swagger-ui endpoints

### Modular Security (Lesson 102)
**Problem**: Security rules becoming unmanageable
**Solution**: Each feature package implements SecurityRules interface

## Build Commands

```bash
# Build
./mvnw clean package

# Run tests
./mvnw test

# Skip tests
./mvnw clean package -DskipTests

# Generate MapStruct mappers
./mvnw compile
```

## Notes for Claude

- This project uses **Spring Boot 3.x** with **Spring Security 6.x** syntax
- JWT tokens are **stateless** - no server-side session
- All entity relationships are properly configured with **cascade** and **orphan removal**
- **MapStruct** generates mapper implementations at compile time
- Database changes require new **Flyway migrations** (not schema auto-generation)
