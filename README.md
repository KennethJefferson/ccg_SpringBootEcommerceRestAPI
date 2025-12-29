# Spring Boot E-Commerce REST API

A production-ready REST API for an e-commerce store, built with Spring Boot following best practices for REST API development.

## Features

- **User Management**: Registration, authentication, profile management
- **Product Catalog**: Browse products by category with full CRUD operations
- **Shopping Cart**: Anonymous cart support with persistent cart management
- **Order Processing**: Create orders from cart with order history
- **Payment Integration**: Stripe Checkout for secure payment processing
- **JWT Authentication**: Stateless authentication with access and refresh tokens
- **Role-Based Access**: Admin and User roles with fine-grained permissions
- **API Documentation**: Swagger/OpenAPI 3.0 with interactive testing

## Technology Stack

| Category | Technology |
|----------|------------|
| Framework | Spring Boot 3.x |
| Security | Spring Security 6.x, JWT |
| Database | MySQL 8.x |
| Migrations | Flyway |
| ORM | Spring Data JPA, Hibernate |
| Mapping | MapStruct |
| Payments | Stripe API |
| Documentation | SpringDoc OpenAPI |
| Build | Maven |
| Utilities | Lombok |

## Quick Start

### Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.x
- Stripe account (for payments)

### Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd Project_SpringBootEcommerceRestAPI
   ```

2. **Configure environment**
   ```bash
   cp .env.example .env
   # Edit .env with your database and Stripe credentials
   ```

3. **Start MySQL**
   ```bash
   # Using Docker
   docker run -d \
     -p 3306:3306 \
     -e MYSQL_ROOT_PASSWORD=password \
     -e MYSQL_DATABASE=store_db \
     --name store-mysql \
     mysql:8
   ```

4. **Run the application**
   ```bash
   ./mvnw spring-boot:run
   ```

5. **Access the API**
   - API: http://localhost:8080
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - API Docs: http://localhost:8080/v3/api-docs

## API Endpoints

### Authentication
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | /auth/login | Login with email/password | No |
| POST | /auth/refresh | Refresh access token | No |

### Users
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | /users | Register new user | No |
| GET | /users/me | Get current user | Yes |
| PUT | /users/me | Update profile | Yes |
| PUT | /users/me/password | Change password | Yes |

### Products
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | /products | List all products | No |
| GET | /products/{id} | Get product by ID | No |
| POST | /products | Create product | Admin |
| PUT | /products/{id} | Update product | Admin |
| DELETE | /products/{id} | Delete product | Admin |

### Cart
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | /carts | Create new cart | No |
| GET | /carts/{id} | Get cart by ID | No |
| POST | /carts/{id}/items | Add item to cart | No |
| PUT | /carts/{id}/items/{itemId} | Update cart item | No |
| DELETE | /carts/{id}/items/{itemId} | Remove from cart | No |
| DELETE | /carts/{id} | Clear cart | No |

### Orders
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | /orders | List user's orders | Yes |
| GET | /orders/{id} | Get order by ID | Yes |

### Checkout
| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | /checkout | Create checkout session | Yes |
| POST | /checkout/webhook | Stripe webhook | No* |

*Secured via Stripe signature verification

## Database Schema

```
users ──┬── profiles (1:1)
        ├── addresses (1:N)
        ├── orders (1:N) ──── order_items (1:N)
        └── carts (1:1) ──── cart_items (1:N)

categories ──── products (1:N)
```

## Test Credentials

### Users
- **Admin**: admin@store.com / admin123
- **User**: user@store.com / user123

### Stripe Test Cards
- **Success**: 4242 4242 4242 4242
- **Decline**: 4000 0000 0000 0002
- **3D Secure**: 4000 0025 0000 3155

Use any future expiry date and any 3-digit CVC.

## Environment Variables

```env
# Database
DB_URL=jdbc:mysql://localhost:3306/store_db
DB_USERNAME=root
DB_PASSWORD=your_password

# JWT Configuration
JWT_SECRET=your-256-bit-secret-key-here-minimum-32-chars
JWT_EXPIRATION=86400000

# Stripe Configuration
STRIPE_SECRET_KEY=sk_test_...
STRIPE_WEBHOOK_SECRET=whsec_...

# Application
WEBSITE_URL=http://localhost:8080
SPRING_PROFILES_ACTIVE=dev
```

## Project Structure

```
src/main/
├── java/com/store/api/
│   ├── config/          # Configuration classes
│   ├── controllers/     # REST controllers
│   ├── dtos/            # Data Transfer Objects
│   ├── entities/        # JPA entities
│   ├── exceptions/      # Custom exceptions
│   ├── filters/         # Security filters
│   ├── mappers/         # MapStruct mappers
│   ├── payments/        # Stripe integration
│   ├── repositories/    # Spring Data repos
│   ├── services/        # Business logic
│   └── validation/      # Custom validators
└── resources/
    ├── application.yaml
    ├── application-dev.yaml
    ├── application-prod.yaml
    └── db/migration/    # Flyway migrations
```

## Development

### Build
```bash
./mvnw clean package
```

### Run Tests
```bash
./mvnw test
```

### Run with Profile
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### Format Code
```bash
./mvnw spotless:apply
```

## Deployment

### Railway (Recommended)

1. Connect GitHub repository to Railway
2. Add MySQL service
3. Configure environment variables
4. Deploy automatically on push

### Docker

```dockerfile
FROM eclipse-temurin:17-jre
COPY target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

```bash
docker build -t store-api .
docker run -p 8080:8080 --env-file .env store-api
```

## Architecture Highlights

### Modular Security (Lesson 102)
Each feature package defines its own security rules via `SecurityRules` interface:
- ProductSecurityRules
- AuthSecurityRules
- CartSecurityRules
- PaymentSecurityRules
- etc.

### Payment Gateway Abstraction (Lesson 86)
Stripe implementation decoupled via `PaymentGateway` interface for easy provider swapping.

### Aggregate Root Pattern
Cart and Order entities are aggregate roots that manage their child items internally.

## Course Reference

Built following **"Code With Mosh - Spring Boot: Mastering REST API Development"**

Key lessons implemented:
- Database-first workflow with Flyway
- JWT authentication and refresh tokens
- Role-based authorization
- Stripe Checkout integration
- Webhook handling with signature verification
- Production deployment to Railway

## License

MIT License - See [LICENSE](LICENSE) for details.

## Support

For issues and questions, please open a GitHub issue.

---

Built with ❤️ using Spring Boot
