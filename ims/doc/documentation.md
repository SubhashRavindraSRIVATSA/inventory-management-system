# Inventory Management System (IMS) - Technical & API Documentation

## Overview
The Inventory Management System (IMS) is a Spring Boot 3 application designed to manage products, categories, suppliers, inventory levels, and user authentication/authorization with Spring Security (JWT support).

---

## Architecture & Layers
- **Client Layer:** REST clients (Postman, Frontend UI).
- **Controller Layer:** REST endpoints annotated with `@RestController` under `/api/...`.
- **Service Layer:** Business logic handling and DTO mapping.
- **Repository Layer:** Spring Data JPA interfaces communicating with H2 / MySQL.
- **Security Layer:** JWT-based stateless authentication (`JwtAuthenticationFilter`, `JwtService`, `CustomUserDetailsService`).

---

## Core REST Endpoints

### 1. Products (`/api/products`)
- `POST /api/products` - Create a new product.
- `PUT /api/products/{id}` - Update an existing product.
- `DELETE /api/products/{id}` - Delete a product.
- `GET /api/products/{id}` - Get product by numeric ID.
- `GET /api/products` - Get all products.
- `GET /api/products/category/{categoryId}` - Get products by category ID.
- `GET /api/products/status/{status}` - Get products by status (e.g. `IN_STOCK`, `OUT_OF_STOCK`, `DISCONTINUED`).
- `GET /api/products/search?keyword=...` - Search products by keyword.
- `GET /api/products/{categoryName}` - Get products by category name (case-insensitive search).

### 2. Categories (`/api/categories`)
- `POST /api/categories` - Create category.
- `PUT /api/categories/{id}` - Update category.
- `DELETE /api/categories/{id}` - Delete category.
- `GET /api/categories/{id}` - Get category by ID.
- `GET /api/categories` - Get all categories.
- `GET /api/categories/root` - Get root categories.
- `GET /api/categories/{parentId}/subcategories` - Get subcategories for a given parent ID.
