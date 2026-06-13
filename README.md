# 🔐 Auth Service — HandMadeHub Microservices

Part of the **HandMadeHub** e-commerce platform built as an event-driven microservices architecture using Spring Boot.

---

## 📌 Overview

The Auth Service handles all authentication and user management for the HandMadeHub platform. It issues JWT access and refresh tokens, manages role-based access control, and exposes user profile management endpoints.

---

## 🚀 Tech Stack

| Technology | Purpose |
|---|---|
| Spring Boot 4.x | Backend framework |
| Spring Security | Authentication & Authorization |
| PostgreSQL (Supabase) | Cloud database |
| JWT (jjwt 0.12.6) | Token generation & validation |
| Lombok | Boilerplate reduction |
| Maven | Dependency management |

---

## 📁 Project Structure

```
src/main/java/com/handmadehub/auth_service/
├── controller/
│   ├── AuthController.java       # Auth endpoints
│   └── UserController.java       # User management endpoints
├── dto/
│   ├── RegisterRequest.java
│   ├── LoginRequest.java
│   ├── RefreshTokenRequest.java
│   ├── AuthResponse.java
│   ├── UpdateProfileRequest.java
│   └── UpdateRoleRequest.java
├── entity/
│   └── User.java                 # User entity with roles
├── repository/
│   └── UserRepository.java
├── security/
│   ├── JwtUtil.java              # JWT generation & validation
│   ├── JwtFilter.java            # JWT middleware
│   └── SecurityConfig.java       # Security configuration
├── service/
│   └── AuthService.java          # Business logic
├── exception/
│   └── GlobalExceptionHandler.java
└── AuthServiceApplication.java
```

---

## 🔗 API Endpoints

### Auth Routes (Public)

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login user |
| POST | `/api/auth/refresh` | Refresh access token |

### Auth Routes (Protected)

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/logout` | Logout user |
| GET | `/api/auth/me` | Get current user |

### User Routes (Protected)

| Method | Endpoint | Description | Access |
|---|---|---|---|
| GET | `/api/users/profile` | Get profile | Authenticated |
| PUT | `/api/users/profile` | Update profile | Authenticated |
| GET | `/api/users/admin/all` | Get all users | SuperAdmin |
| PUT | `/api/users/:id/role` | Update user role | SuperAdmin |

---

## 👥 Roles

```
USER        → Default role, can shop
ADMIN       → Can manage products and orders
SUPERADMIN  → Full access including user management
```

---

## ⚙️ Environment Variables

Create a `.env` file in the root directory:

```env
DB_URL=jdbc:postgresql://your-supabase-host:5432/postgres
DB_USERNAME=postgres
DB_PASSWORD=your_password
JWT_ACCESS_SECRET=your_access_secret_min_32_chars
JWT_REFRESH_SECRET=your_refresh_secret_min_32_chars
```

---

## 🏃 Running Locally

```bash
# Clone the repo
git clone https://github.com/Dosscyril/handmadehub-auth-service.git
cd handmadehub-auth-service

# Create .env file with your credentials
cp .env.example .env

# Run the service
./mvnw spring-boot:run
```

Service runs on **http://localhost:8081**

---

## 📦 Sample Requests

### Register
```json
POST /api/auth/register
{
  "name": "Bunty",
  "email": "bunty@example.com",
  "password": "password123"
}
```

### Login
```json
POST /api/auth/login
{
  "email": "bunty@example.com",
  "password": "password123"
}
```

### Get Profile
```
GET /api/auth/me
Authorization: Bearer <accessToken>
```

---

## 🔒 JWT Token Flow

```
Register/Login → Access Token (15 min) + Refresh Token (7 days)
                        ↓
              Access Token expires
                        ↓
POST /api/auth/refresh → New Access Token
                        ↓
              Logout → Refresh Token cleared from DB
```

---

## 🌐 Part of HandMadeHub Microservices

| Service | Port | Status |
|---|---|---|
| **auth-service** | 8081 | ✅ Live |
| product-service | 8082 | ✅ Live |
| cart-service | 8083 | 🔨 Building |
| order-service | 8084 | 🔨 Building |
| payment-service | 8085 | 🔨 Building |
| api-gateway | 8080 | 🔨 Building |

---

## 👨‍💻 Author

**Doss Cyril (Bunty)**
- GitHub: [@Dosscyril](https://github.com/Dosscyril)
- Email: dosscyrill@gmail.com
