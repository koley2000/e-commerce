# E-Commerce Application

A comprehensive e-commerce backend system built with Spring Boot 4.0 and PostgreSQL. This application provides a complete ecosystem for managing products, users, orders, payments, and reviews with robust security and role-based access control.

---

## Key Features

- Multi-role authentication (Customer, Seller, Admin) with JWT
- User management, product catalog, shopping cart
- Order management with status tracking
- Payment processing with multiple methods
- Product reviews and ratings
- Admin analytics and system configuration

---

## System Architecture & Database Design

**System Architecture:** 
![system-arch](./assets/sys_arch.png)


**Database Design:**
![database-schema](./assets/db_schema.png)

---

## Tech Stack

**Backend:** Spring Boot 4.0, Spring Security, Spring Data JPA  
**Database:** PostgreSQL 12+, Hibernate  
**Authentication:** JWT (JJWT 0.11.5, BCrypt)  
**API Documentation:** SpringDoc OpenAPI 2.8.4, Swagger UI  
**Build:** Maven, Java 25  
**Tools:** Lombok, Spring Boot DevTools

---

## Security

**Authentication:** JWT-based with BCrypt password hashing  
**Authorization:** Role-based access control (ADMIN, SELLER, CUSTOMER)  
**Session:** Stateless (SessionCreationPolicy.STATELESS)  
**Public Endpoints:** `/api/auth/register`, `/api/auth/login`, `/api/products/getall`, `/swagger-ui/**`  
**Protected Endpoints:** Require valid JWT token and appropriate role

---

## API Documentation

**Swagger UI:** `http://localhost:8080/swagger-ui.html`

### Available API Endpoints

#### Authentication (`/api/auth`)
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|----------------|
| <img alt="Static Badge" src="https://img.shields.io/badge/post-green?style=for-the-badge"> | `/api/auth/register` | Register new user | No |
| <img alt="Static Badge" src="https://img.shields.io/badge/post-green?style=for-the-badge"> | `/api/auth/login` | User login (returns JWT token) | No |

#### User Management (`/api/user`)
| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|----------------|
| <img alt="Static Badge" src="https://img.shields.io/badge/get-blue?style=for-the-badge"> | `/api/user/{id}` | Get user profile | Yes |
| <img alt="Static Badge" src="https://img.shields.io/badge/put-yellow?style=for-the-badge"> | `/api/user/{id}` | Update user profile | Yes |
| <img alt="Static Badge" src="https://img.shields.io/badge/get-blue?style=for-the-badge"> | `/api/user/profile` | Get current user profile | Yes |

#### Products (`/api/products`)
| Method | Endpoint | Description | Auth Required | Role | Pagination |
|--------|----------|-------------|-------|------|-------------|
| <img alt="Static Badge" src="https://img.shields.io/badge/get-blue?style=for-the-badge"> | `/api/products/search` | Search products (query, category, price filters) | No | ALL | Yes |
| <img alt="Static Badge" src="https://img.shields.io/badge/get-blue?style=for-the-badge"> | `/api/products/get-all-for-seller` | Get seller's products | Yes | SELLER | Yes |
| <img alt="Static Badge" src="https://img.shields.io/badge/get-blue?style=for-the-badge"> | `/api/products/get-by-id` | Get product details | No | ALL | - |
| <img alt="Static Badge" src="https://img.shields.io/badge/post-green?style=for-the-badge"> | `/api/products/add` | Add new product | Yes | SELLER | - |
| <img alt="Static Badge" src="https://img.shields.io/badge/put-yellow?style=for-the-badge"> | `/api/products/update` | Update product | Yes | SELLER | - |
| <img alt="Static Badge" src="https://img.shields.io/badge/delete-red?style=for-the-badge"> | `/api/products/delete` | Delete product | Yes | SELLER | - |

#### Categories (`/api/category`)
| Method | Endpoint | Description | Auth Required | Role |
|--------|----------|-------------|----------------|------|
| <img alt="Static Badge" src="https://img.shields.io/badge/get-blue?style=for-the-badge"> | `/api/category/getall` | Get all categories | No | ALL |
| <img alt="Static Badge" src="https://img.shields.io/badge/post-green?style=for-the-badge"> | `/api/category/add` | Create category | Yes | ADMIN |
| <img alt="Static Badge" src="https://img.shields.io/badge/put-yellow?style=for-the-badge"> | `/api/category/update/{id}` | Update category | Yes | ADMIN |

#### Shopping Cart (`/api/cart`)
| Method | Endpoint | Description | Auth Required | Role |
|--------|----------|-------------|----------------|------|
| <img alt="Static Badge" src="https://img.shields.io/badge/get-blue?style=for-the-badge"> | `/api/cart` | Get current user's cart | Yes | CUSTOMER |
| <img alt="Static Badge" src="https://img.shields.io/badge/post-green?style=for-the-badge"> | `/api/cart/add` | Add item to cart | Yes | CUSTOMER |
| <img alt="Static Badge" src="https://img.shields.io/badge/delete-red?style=for-the-badge"> | `/api/cart/remove/{itemId}` | Remove item from cart | Yes | CUSTOMER |
| <img alt="Static Badge" src="https://img.shields.io/badge/put-yellow?style=for-the-badge"> | `/api/cart/update/{itemId}` | Update cart item quantity | Yes | CUSTOMER |

#### Orders (`/api/orders`)
| Method | Endpoint | Description | Auth Required | Role | Pagination |
|--------|----------|-------------|-------|------|-------------|
| <img alt="Static Badge" src="https://img.shields.io/badge/post-green?style=for-the-badge"> | `/api/orders/add-item` | Add item to order | Yes | CUSTOMER | - |
| <img alt="Static Badge" src="https://img.shields.io/badge/get-blue?style=for-the-badge"> | `/api/orders/get-all-orders` | Get user's orders | Yes | CUSTOMER | Yes |
| <img alt="Static Badge" src="https://img.shields.io/badge/get-blue?style=for-the-badge"> | `/api/orders/get-order-byId` | Get order details by ID | Yes | CUSTOMER | - |
| <img alt="Static Badge" src="https://img.shields.io/badge/put-yellow?style=for-the-badge"> | `/api/orders/checkout` | Checkout order | Yes | CUSTOMER | - |
| <img alt="Static Badge" src="https://img.shields.io/badge/delete-red?style=for-the-badge"> | `/api/orders/remove-item` | Remove item from order | Yes | CUSTOMER | - |
| <img alt="Static Badge" src="https://img.shields.io/badge/put-yellow?style=for-the-badge"> | `/api/orders/cancel` | Cancel order | Yes | CUSTOMER | - |

#### Payments (`/api/payment`)
| Method | Endpoint | Description | Auth Required | Role |
|--------|----------|-------------|----------------|------|
| <img alt="Static Badge" src="https://img.shields.io/badge/post-green?style=for-the-badge"> | `/api/payment/process` | Process payment | Yes | CUSTOMER |
| <img alt="Static Badge" src="https://img.shields.io/badge/get-blue?style=for-the-badge"> | `/api/payment/{id}` | Get payment details | Yes | CUSTOMER/ADMIN |
| <img alt="Static Badge" src="https://img.shields.io/badge/get-blue?style=for-the-badge"> | `/api/payment/order/{orderId}` | Get payments for order | Yes | CUSTOMER/ADMIN |

#### Reviews (`/api/review`)
| Method | Endpoint | Description | Auth Required | Role |
|--------|----------|-------------|----------------|------|
| <img alt="Static Badge" src="https://img.shields.io/badge/post-green?style=for-the-badge"> | `/api/review/add` | Add product review | Yes | CUSTOMER |
| <img alt="Static Badge" src="https://img.shields.io/badge/get-blue?style=for-the-badge"> | `/api/review/product/{productId}` | Get product reviews | No | ALL |
| <img alt="Static Badge" src="https://img.shields.io/badge/delete-red?style=for-the-badge"> | `/api/review/{id}` | Delete review | Yes | CUSTOMER |

#### Addresses (`/api/address`)
| Method | Endpoint | Description | Auth Required | Role |
|--------|----------|-------------|----------------|------|
| <img alt="Static Badge" src="https://img.shields.io/badge/get-blue?style=for-the-badge"> | `/api/address` | Get user's addresses | Yes | CUSTOMER/SELLER |
| <img alt="Static Badge" src="https://img.shields.io/badge/post-green?style=for-the-badge"> | `/api/address/add` | Add new address | Yes | CUSTOMER/SELLER |
| <img alt="Static Badge" src="https://img.shields.io/badge/put-yellow?style=for-the-badge"> | `/api/address/{id}` | Update address | Yes | CUSTOMER/SELLER |
| <img alt="Static Badge" src="https://img.shields.io/badge/delete-red?style=for-the-badge"> | `/api/address/{id}` | Delete address | Yes | CUSTOMER/SELLER |

#### Admin (`/api/admin`)
| Method | Endpoint | Description | Auth Required | Role |
|--------|----------|-------------|----------------|------|
| <img alt="Static Badge" src="https://img.shields.io/badge/get-blue?style=for-the-badge"> | `/api/admin/users` | Get all users | Yes | ADMIN |
| <img alt="Static Badge" src="https://img.shields.io/badge/get-blue?style=for-the-badge"> | `/api/admin/orders` | Get all orders | Yes | ADMIN |
| <img alt="Static Badge" src="https://img.shields.io/badge/get-blue?style=for-the-badge"> | `/api/admin/stats` | System statistics | Yes | ADMIN |
| <img alt="Static Badge" src="https://img.shields.io/badge/put-yellow?style=for-the-badge"> | `/api/admin/user/{id}/role` | Change user role | Yes | ADMIN |

#### Seller (`/api/seller`)
| Method | Endpoint | Description | Auth Required | Role |
|--------|----------|-------------|----------------|------|
| <img alt="Static Badge" src="https://img.shields.io/badge/get-blue?style=for-the-badge"> | `/api/seller/orders` | Seller's orders | Yes | SELLER |
| <img alt="Static Badge" src="https://img.shields.io/badge/get-blue?style=for-the-badge"> | `/api/seller/products` | Seller's products | Yes | SELLER |
| <img alt="Static Badge" src="https://img.shields.io/badge/get-blue?style=for-the-badge"> | `/api/seller/dashboard` | Seller dashboard with stats | Yes | SELLER |

---

### Pagination Support

The following endpoints support pagination:

**Products:**
- `GET /api/products/search` - Search with pagination
- `GET /api/products/get-all-for-seller` - Seller's products with pagination

**Orders:**
- `GET /api/orders/get-all-orders` - User's orders with pagination

**Query Parameters:**
```
?page=0&size=10&sort=createdAt,desc
```

- `page` - Page number (0-indexed, default: 0)
- `size` - Items per page (default: 20)
- `sort` - Sort field and direction (field,asc|desc; can be repeated)

**Example Requests:**
```
GET /api/products/search?query=laptop&page=0&size=10
GET /api/products/get-all-for-seller?page=0&size=20&sort=price,desc
GET /api/orders/get-all-orders?page=0&size=15&sort=createdAt,desc
```

**Response Format:**
```json
{
  "content": [ /* array of items */ ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10,
    "totalElements": 45,
    "totalPages": 5
  }
}
```

---

## Setup Guide

**Prerequisites:** Java 25+, Maven 3.6+, PostgreSQL 12+

**Quick Start:**

```bash
# Clone & navigate
git clone <repository-url> && cd e-commerce

# Create database
psql -U postgres -c "CREATE DATABASE \"e-commerce\";"

# Update application.properties
# - Set database URL, username, password
# - Set JWT secret (min 32 characters)

# Build & run
mvn clean install
mvn spring-boot:run

# Access
Browser: http://localhost:8080/swagger-ui.html
API Docs: http://localhost:8080/v3/api-docs
```

---

## Future Improvements

**Short-term:** Email notifications, product images, wishlist, advanced filters, inventory alerts, order tracking, discounts

**Medium-term:** User ratings, WebSocket notifications, payment gateway integration (Stripe/PayPal), seller analytics, product variants, bulk operations, i18n

**Long-term:** Microservices, Redis caching, RabbitMQ/Kafka, Elasticsearch, rate limiting, mobile apps, admin dashboard, GraphQL, GDPR compliance, ML recommendations

**DevOps:** Docker, Kubernetes, CI/CD (GitHub Actions), monitoring (ELK/Prometheus), load balancing, database replication

---

