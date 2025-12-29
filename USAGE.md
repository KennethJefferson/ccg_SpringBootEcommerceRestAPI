# Usage Guide - Spring Boot E-Commerce REST API

This guide covers common workflows and usage patterns for the e-commerce API.

## Table of Contents

1. [Getting Started](#getting-started)
2. [Authentication Flow](#authentication-flow)
3. [Shopping Flow](#shopping-flow)
4. [Admin Operations](#admin-operations)
5. [Webhook Setup](#webhook-setup)
6. [Postman Collection](#postman-collection)
7. [Common Scenarios](#common-scenarios)

---

## Getting Started

### First-Time Setup

1. **Start the application**
   ```bash
   ./mvnw spring-boot:run
   ```

2. **Verify it's running**
   ```bash
   curl http://localhost:8080/
   # Should return: "Store API is running!"
   ```

3. **Access Swagger UI**
   Open http://localhost:8080/swagger-ui.html in your browser.

### Test with Seed Data

The database is pre-populated with:
- 5 categories
- 17 products
- 2 test users (admin and regular user)

---

## Authentication Flow

### 1. Register a New User

```bash
curl -X POST http://localhost:8080/users \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "securePassword123",
    "firstName": "John",
    "lastName": "Doe"
  }'
```

**Response:**
```json
{
  "id": 3,
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "role": "USER"
}
```

### 2. Login

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "securePassword123"
  }'
```

**Response:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "expiresIn": 86400000
}
```

### 3. Use Access Token

```bash
curl http://localhost:8080/users/me \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

### 4. Refresh Token When Expired

```bash
curl -X POST http://localhost:8080/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }'
```

---

## Shopping Flow

### Complete Purchase Workflow

#### Step 1: Browse Products

```bash
# Get all products
curl http://localhost:8080/products

# Get products by category
curl http://localhost:8080/products?categoryId=1

# Get single product
curl http://localhost:8080/products/1
```

#### Step 2: Create a Cart

```bash
curl -X POST http://localhost:8080/carts
```

**Response:**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "items": [],
  "totalPrice": 0.00
}
```

**Save the cart ID** for subsequent requests.

#### Step 3: Add Items to Cart

```bash
curl -X POST http://localhost:8080/carts/550e8400-e29b-41d4-a716-446655440000/items \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1,
    "quantity": 2
  }'
```

#### Step 4: View Cart

```bash
curl http://localhost:8080/carts/550e8400-e29b-41d4-a716-446655440000
```

**Response:**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "items": [
    {
      "id": 1,
      "product": {
        "id": 1,
        "name": "Wireless Bluetooth Headphones",
        "price": 149.99
      },
      "quantity": 2
    }
  ],
  "totalPrice": 299.98
}
```

#### Step 5: Update Cart Item

```bash
curl -X PUT http://localhost:8080/carts/550e8400-e29b-41d4-a716-446655440000/items/1 \
  -H "Content-Type: application/json" \
  -d '{
    "quantity": 3
  }'
```

#### Step 6: Checkout (Requires Authentication)

```bash
curl -X POST http://localhost:8080/checkout \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "cartId": "550e8400-e29b-41d4-a716-446655440000"
  }'
```

**Response:**
```json
{
  "orderId": 1,
  "checkoutUrl": "https://checkout.stripe.com/pay/cs_test_..."
}
```

#### Step 7: Complete Payment

1. Open the `checkoutUrl` in a browser
2. Enter test card: `4242 4242 4242 4242`
3. Use any future expiry date and any CVC
4. Complete the payment

#### Step 8: View Order

```bash
curl http://localhost:8080/orders/1 \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

**Response:**
```json
{
  "id": 1,
  "status": "PAID",
  "items": [...],
  "totalPrice": 449.97,
  "createdAt": "2024-12-29T10:30:00Z"
}
```

---

## Admin Operations

### Login as Admin

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@store.com",
    "password": "admin123"
  }'
```

### Create a Product

```bash
curl -X POST http://localhost:8080/products \
  -H "Authorization: Bearer ADMIN_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "New Product",
    "description": "Product description",
    "price": 99.99,
    "stockQuantity": 100,
    "categoryId": 1,
    "imageUrl": "https://example.com/image.jpg",
    "isActive": true
  }'
```

### Update a Product

```bash
curl -X PUT http://localhost:8080/products/1 \
  -H "Authorization: Bearer ADMIN_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Updated Product Name",
    "price": 129.99
  }'
```

### Delete a Product

```bash
curl -X DELETE http://localhost:8080/products/1 \
  -H "Authorization: Bearer ADMIN_ACCESS_TOKEN"
```

### View All Orders (Admin)

```bash
curl http://localhost:8080/admin/orders \
  -H "Authorization: Bearer ADMIN_ACCESS_TOKEN"
```

---

## Webhook Setup

### Local Development with Stripe CLI

1. **Install Stripe CLI**
   ```bash
   # macOS
   brew install stripe/stripe-cli/stripe

   # Windows (Chocolatey)
   choco install stripe-cli
   ```

2. **Login to Stripe**
   ```bash
   stripe login
   ```

3. **Forward webhooks to local server**
   ```bash
   stripe listen --forward-to http://localhost:8080/checkout/webhook
   ```

4. **Copy the webhook secret**
   The CLI will display: `Your webhook signing secret is whsec_...`

5. **Update .env**
   ```env
   STRIPE_WEBHOOK_SECRET=whsec_...
   ```

### Production Webhook

1. Go to [Stripe Dashboard > Developers > Webhooks](https://dashboard.stripe.com/webhooks)
2. Add endpoint: `https://your-domain.com/checkout/webhook`
3. Select events:
   - `payment_intent.succeeded`
   - `payment_intent.payment_failed`
4. Copy the signing secret to your production environment

---

## Postman Collection

### Environment Variables

Set these in your Postman environment:

| Variable | Value |
|----------|-------|
| `baseUrl` | `http://localhost:8080` |
| `accessToken` | (set after login) |
| `cartId` | (set after creating cart) |

### Pre-request Script for Auto-Token

Add to collection:
```javascript
// Auto-refresh token if expired
const accessToken = pm.environment.get("accessToken");
const tokenExpiry = pm.environment.get("tokenExpiry");

if (accessToken && tokenExpiry && Date.now() > tokenExpiry) {
    pm.sendRequest({
        url: pm.environment.get("baseUrl") + "/auth/refresh",
        method: "POST",
        header: { "Content-Type": "application/json" },
        body: {
            mode: "raw",
            raw: JSON.stringify({
                refreshToken: pm.environment.get("refreshToken")
            })
        }
    }, function (err, res) {
        const json = res.json();
        pm.environment.set("accessToken", json.accessToken);
        pm.environment.set("tokenExpiry", Date.now() + json.expiresIn);
    });
}
```

---

## Common Scenarios

### Scenario 1: Guest Adds Items, Then Logs In

1. Create cart (anonymous)
2. Add items to cart
3. User decides to checkout
4. Login (get access token)
5. Checkout with cart ID and access token
6. Cart is associated with logged-in user

### Scenario 2: Change Password

```bash
curl -X PUT http://localhost:8080/users/me/password \
  -H "Authorization: Bearer ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "currentPassword": "oldPassword123",
    "newPassword": "newSecurePassword456"
  }'
```

### Scenario 3: Admin Creates Category and Products

```bash
# Create category (would need endpoint implementation)
# For now, categories are seeded via V5 migration

# Create multiple products
for i in 1 2 3; do
  curl -X POST http://localhost:8080/products \
    -H "Authorization: Bearer ADMIN_TOKEN" \
    -H "Content-Type: application/json" \
    -d "{
      \"name\": \"Product $i\",
      \"description\": \"Description for product $i\",
      \"price\": $((i * 10)).99,
      \"stockQuantity\": 50,
      \"categoryId\": 1
    }"
done
```

### Scenario 4: Handle Failed Payment

1. Order is created with status `PENDING`
2. User attempts payment but card is declined
3. Stripe sends `payment_intent.payment_failed` webhook
4. Order status changes to `FAILED`
5. User can retry checkout with same order or create new order

### Scenario 5: Order History

```bash
# Get all orders for current user
curl http://localhost:8080/orders \
  -H "Authorization: Bearer ACCESS_TOKEN"

# Filter by status
curl "http://localhost:8080/orders?status=PAID" \
  -H "Authorization: Bearer ACCESS_TOKEN"
```

---

## Error Handling

### Common Error Responses

**401 Unauthorized:**
```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid or expired token"
}
```

**403 Forbidden:**
```json
{
  "status": 403,
  "error": "Forbidden",
  "message": "Admin access required"
}
```

**404 Not Found:**
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Product with id 999 not found"
}
```

**400 Validation Error:**
```json
{
  "status": 400,
  "error": "Bad Request",
  "errors": {
    "email": "must be a valid email address",
    "password": "must be at least 8 characters"
  }
}
```

---

## Tips & Best Practices

1. **Always use HTTPS in production** - JWT tokens must be transmitted securely
2. **Store tokens securely** - Never expose tokens in URLs or logs
3. **Handle token expiry gracefully** - Use refresh token before access token expires
4. **Use cart ID carefully** - Cart IDs are UUIDs and should be stored client-side
5. **Verify webhook signatures** - Never trust unverified webhook requests
6. **Test with Stripe test mode** - Use test keys and test cards during development

---

For more details, see the [README.md](README.md) or access Swagger UI at `/swagger-ui.html`.
