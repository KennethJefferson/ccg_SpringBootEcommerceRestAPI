# Changelog

All notable changes to the Spring Boot E-Commerce REST API project are documented in this file.

## [1.0.0] - 2024-12-29

### Project Completion - All 13 Chunks Generated

This represents the complete implementation of the e-commerce REST API following the "Code With Mosh - Spring Boot: Mastering REST API Development" course.

---

## Chunk 13 - Final (Lessons 100-104)

### Added
- **SecurityRules Interface** (`common/SecurityRules.java`)
  - Modular security configuration pattern
  - Each feature package defines its own rules

- **Feature-Specific Security Rules**
  - `ProductSecurityRules` - Products endpoint authorization
  - `AuthSecurityRules` - Login/refresh endpoint access
  - `CartSecurityRules` - Cart operations for anonymous users
  - `UserSecurityRules` - User registration access
  - `AdminSecurityRules` - Admin-only endpoint protection
  - `SwaggerSecurityRules` - API documentation access
  - `PaymentSecurityRules` - Webhook and checkout URLs

- **Documentation Files**
  - `README.md` - Project overview and quick start
  - `CLAUDE.md` - Claude Code instructions
  - `USAGE.md` - Detailed usage guide
  - `CHANGELOG.md` - Version history

### Changed
- **SecurityConfig.java**
  - Refactored to use modular SecurityRules pattern
  - Auto-discovers and applies feature security rules
  - Cleaner, more maintainable configuration

- **StripePaymentGateway.java**
  - Fixed metadata issue (Lesson 103)
  - Order ID now added to PaymentIntent metadata (not session)
  - Added `createPaymentIntentData()` helper method
  - Improved error handling for missing order_id

### Fixed
- **Webhook metadata bug** - Order ID was being added to session metadata but extracted from PaymentIntent metadata in webhook handler

---

## Chunk 12 (Lessons 92-99)

### Added
- JWT configuration improvements
- Logging filter for request/response tracking
- Additional checkout endpoints
- Order status tracking

### Changed
- Enhanced error handling in payment flow
- Improved webhook signature verification

---

## Chunk 11 (Lessons 85-91)

### Added
- Stripe Checkout integration
- Payment webhook handling
- CheckoutService and CheckoutController
- PaymentGateway interface for abstraction
- StripePaymentGateway implementation
- PaymentResult and WebhookRequest DTOs

### Changed
- Order entity updated with payment fields
- Added PaymentException for payment errors

---

## Chunk 10 (Lessons 78-84)

### Added
- Order management system
- OrderService for business logic
- OrderController REST endpoints
- Order DTOs and mappers

### Changed
- Cart-to-Order conversion logic
- User entity relationships updated

---

## Chunk 9 (Lessons 71-77)

### Added
- Role-based authorization (ADMIN/USER)
- AdminController for admin operations
- Enhanced security configuration
- Method-level security annotations

### Changed
- User entity with role field
- V3 migration for role column

---

## Chunk 8 (Lessons 64-70)

### Added
- JWT authentication implementation
- JwtService for token generation/validation
- JwtAuthenticationFilter
- AuthController for login/refresh
- JwtConfig for token settings

### Changed
- SecurityConfig with JWT filter chain
- User entity implements UserDetails

---

## Chunk 7 (Lessons 57-63)

### Added
- Spring Security configuration
- UserDetailsService implementation
- BCrypt password encoding
- Basic authentication setup

### Changed
- User entity with password field
- Registration with password hashing

---

## Chunk 6 (Lessons 50-56)

### Added
- CartService for cart operations
- CartController REST endpoints
- Add/update/remove cart items
- Cart total calculation

### Changed
- Cart entity with business logic methods
- CartItem management through aggregate root

---

## Chunk 5 (Lessons 43-49)

### Added
- Custom validation annotations (@Lowercase)
- LowercaseValidator implementation
- ChangePasswordRequest DTO
- Enhanced error responses

### Changed
- User DTOs with validation
- Global exception handler improvements

---

## Chunk 4 (Lessons 36-42)

### Added
- ProductController with full CRUD
- UserController for profile management
- ProductMapper and UserMapper (MapStruct)
- UpdateUserRequest DTO
- Custom exceptions (ProductNotFoundException, UserNotFoundException)
- GlobalExceptionHandler

### Changed
- Enhanced DTO validation
- Standardized error responses

---

## Chunk 3 (Lessons 29-35)

### Added
- MapStruct mappers (CartMapper, OrderMapper)
- OrderStatus enum
- Additional DTOs for cart and order items
- Cart item request/response DTOs

### Changed
- Entity relationships refined
- Repository query methods added

---

## Chunk 2 (Lessons 22-28)

### Added
- All DTO classes
- Role enum for user authorization
- HomeController for health check
- HTML templates (index, hello)

### Changed
- Entity relationships with cascade options
- Repository interfaces with custom queries

---

## Chunk 1 (Lessons 1-21)

### Added
- **Project Setup**
  - pom.xml with all dependencies
  - application.yaml configuration files
  - .env and .env.example templates
  - .gitignore for Java/Maven

- **Database Migrations**
  - V1: Initial tables (users, profiles, addresses, categories, products)
  - V2: Cart tables (carts, cart_items)
  - V3: Role column for users
  - V4: Order tables (orders, order_items)
  - V5: Seed data with categories, products, test users

- **JPA Entities**
  - User, Profile, Address
  - Category, Product
  - Cart, CartItem
  - Order, OrderItem

- **Spring Data Repositories**
  - All repository interfaces with JpaRepository extension

- **Main Application**
  - StoreApiApplication entry point

---

## Architecture Patterns Implemented

### Database-First Workflow
- Flyway migrations define schema
- Entities match database structure
- No auto DDL generation

### Aggregate Root Pattern
- Cart manages CartItems
- Order manages OrderItems
- Children modified through parent

### Information Expert Principle
- Entities contain domain logic
- getTotalPrice(), addItem(), clear()
- Business rules in domain model

### Modular Security
- SecurityRules interface
- Feature packages own their rules
- Auto-discovery via Spring

### Payment Gateway Abstraction
- PaymentGateway interface
- StripePaymentGateway implementation
- Easy provider switching

---

## Database Schema Summary

### Tables Created
1. `users` - User accounts with roles
2. `profiles` - Extended user information
3. `addresses` - User shipping/billing addresses
4. `categories` - Product categories
5. `products` - Store products
6. `carts` - Shopping carts
7. `cart_items` - Items in carts
8. `orders` - Customer orders
9. `order_items` - Items in orders

### Seed Data
- 5 categories (Electronics, Clothing, Books, Home & Garden, Sports)
- 17 products across categories
- 1 admin user (admin@store.com)
- 1 regular user (user@store.com)

---

## API Endpoints Summary

### Public (21 endpoints)
- Products browsing (GET)
- User registration (POST)
- Authentication (POST login/refresh)
- Cart operations (ALL)
- Swagger documentation (GET)

### Authenticated
- User profile management
- Order viewing
- Checkout

### Admin Only
- Product CRUD (POST/PUT/DELETE)
- Admin dashboard

---

## Contributors

- **Course Instructor**: Mosh Hamedani (Code With Mosh)
- **Project Generation**: Claude Code

---

## License

MIT License - See LICENSE file for details.
