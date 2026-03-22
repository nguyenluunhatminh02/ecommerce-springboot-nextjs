# E-Commerce Platform - Hướng Dẫn Cài Đặt & Chạy Dự Án

## Mục Lục

- [Tổng Quan](#tổng-quan)
- [Kiến Trúc Hệ Thống](#kiến-trúc-hệ-thống)
- [Yêu Cầu Hệ Thống](#yêu-cầu-hệ-thống)
- [Cấu Trúc Dự Án](#cấu-trúc-dự-án)
- [Cài Đặt & Chạy](#cài-đặt--chạy)
  - [Bước 1: Khởi Động Cơ Sở Dữ Liệu](#bước-1-khởi-động-cơ-sở-dữ-liệu)
  - [Bước 2: Chạy Backend Spring Boot](#bước-2-chạy-backend-spring-boot)
  - [Bước 3: Chạy Frontend Next.js](#bước-3-chạy-frontend-nextjs)
  - [Bước 4: Chạy ML Recommendation Service](#bước-4-chạy-ml-recommendation-service)
  - [Bước 5: Seed Dữ Liệu](#bước-5-seed-dữ-liệu)
  - [Bước 6: Train ML Models](#bước-6-train-ml-models)
- [Biến Môi Trường](#biến-môi-trường)
- [Tài Khoản Mặc Định](#tài-khoản-mặc-định)
- [API Documentation](#api-documentation)
- [Tính Năng Chính](#tính-năng-chính)
- [Chạy Bằng Docker](#chạy-bằng-docker)
- [Testing](#testing)

---

## Tổng Quan

Đây là một nền tảng thương mại điện tử full-stack bao gồm:

| Service | Công Nghệ | Port |
|---------|-----------|------|
| **Backend API** | Spring Boot 3.2.3, Java 21 | 8081 |
| **Frontend** | Next.js 16, React 19, TypeScript | 3001 |
| **ML Service** | FastAPI, Python 3.11, scikit-learn | 8000 |
| **Database** | PostgreSQL 16 | 5432 |
| **Cache** | Redis 7 | 6379 |

---

## Kiến Trúc Hệ Thống

```
┌──────────────┐     ┌───────────────────┐     ┌──────────────────────┐
│   Frontend   │────▶│  Backend API      │────▶│  PostgreSQL 16       │
│  Next.js     │     │  Spring Boot 3.2  │     │  ecommerce_springboot│
│  Port: 3001  │     │  Port: 8081       │────▶│  Port: 5432          │
└──────────────┘     └───────┬───────────┘     └──────────────────────┘
                             │
                             ▼
                     ┌───────────────┐     ┌──────────────────────┐
                     │  Redis 7      │     │  ML Service          │
                     │  Port: 6379   │     │  FastAPI (Python)    │
                     │  Cache/Token  │     │  Port: 8000          │
                     └───────────────┘     │  SVD + NMF Models    │
                                           └──────────────────────┘
```

---

## Yêu Cầu Hệ Thống

| Phần Mềm | Phiên Bản |
|-----------|-----------|
| Java (JDK) | 21+ |
| Maven | 3.9+ |
| Node.js | 18+ |
| npm | 9+ |
| Python | 3.11+ |
| Docker & Docker Compose | Latest |
| Git | Latest |

---

## Cấu Trúc Dự Án

```
ecommerce-springboot/
├── backend-springboot/          # Spring Boot Backend API
│   ├── src/main/java/com/ecommerce/
│   │   ├── config/              # Security, Redis, WebSocket, CORS config
│   │   ├── controller/          # REST API controllers
│   │   ├── dto/                 # Data Transfer Objects
│   │   ├── entity/              # JPA entities
│   │   ├── enums/               # Enum types
│   │   ├── exception/           # Global exception handling
│   │   ├── mapper/              # MapStruct mappers
│   │   ├── repository/          # Spring Data JPA repositories
│   │   ├── security/            # JWT, OAuth2, filters
│   │   ├── service/             # Business logic
│   │   └── ...
│   ├── src/main/resources/
│   │   └── application.yml      # Application configuration
│   ├── docker-compose.yml       # PostgreSQL + Redis + App
│   ├── Dockerfile               # Multi-stage Docker build
│   ├── pom.xml                  # Maven dependencies
│   ├── seed-data.sql            # Dữ liệu seed chính
│   ├── seed-data-fix.sql        # Dữ liệu seed bổ sung
│   └── .env                     # Biến môi trường (không push lên git)
│
├── frontend-springboot/         # Next.js Frontend
│   ├── src/
│   │   ├── app/                 # App Router pages
│   │   │   ├── (auth)/          # Login, Register, Forgot Password
│   │   │   ├── (main)/          # Public pages (products, cart, checkout)
│   │   │   ├── admin/           # Admin dashboard
│   │   │   └── seller/          # Seller dashboard
│   │   ├── components/          # Reusable UI components
│   │   ├── services/            # API service layer
│   │   ├── store/               # State management (Zustand)
│   │   ├── lib/                 # Utilities
│   │   └── types/               # TypeScript types
│   ├── e2e/                     # Playwright E2E tests
│   ├── package.json
│   └── .env.local               # Frontend env vars
│
├── ml-recommendation-service/   # Python ML Service
│   ├── app/
│   │   ├── api/routes/          # FastAPI routes
│   │   ├── models/              # SVD & NMF models
│   │   ├── services/            # Training, cache, data services
│   │   ├── schemas/             # Pydantic schemas
│   │   ├── utils/               # Logger, matrix builder, metrics
│   │   ├── config.py            # Configuration
│   │   └── main.py              # FastAPI application entry
│   ├── ml/models/               # Trained model files (.pkl)
│   ├── requirements.txt
│   ├── Dockerfile
│   └── docker-compose.yml
│
└── doc.md                       # File này
```

---

## Cài Đặt & Chạy

### Bước 1: Khởi Động Cơ Sở Dữ Liệu

Sử dụng Docker Compose để chạy PostgreSQL và Redis:

```bash
cd backend-springboot
docker-compose up -d postgres redis
```

Hoặc cài đặt PostgreSQL và Redis trực tiếp trên máy:

- **PostgreSQL**: Tạo database `ecommerce_springboot`
  ```sql
  CREATE DATABASE ecommerce_springboot;
  ```
- **Redis**: Chạy trên port mặc định 6379

Kiểm tra kết nối:
```bash
# PostgreSQL
psql -h localhost -p 5432 -U postgres -d ecommerce_springboot

# Redis
redis-cli ping
# → PONG
```

---

### Bước 2: Chạy Backend Spring Boot

#### 2.1 Cấu hình biến môi trường

Tạo file `backend-springboot/.env`:

```env
# Database
DB_NAME=ecommerce_springboot
DB_USERNAME=postgres
DB_PASSWORD=postgres

# Redis
REDIS_PASSWORD=

# JWT
JWT_SECRET=your-secret-key-at-least-256-bits-long-for-hs256-algorithm

# OAuth2 - Google (tuỳ chọn)
GOOGLE_CLIENT_ID=your-google-client-id
GOOGLE_CLIENT_SECRET=your-google-client-secret

# OAuth2 - GitHub (tuỳ chọn)
GITHUB_CLIENT_ID=your-github-client-id
GITHUB_CLIENT_SECRET=your-github-client-secret
GITHUB_CALLBACK_URL=http://localhost:8081/login/oauth2/code/github

# Mail (tuỳ chọn - dùng cho xác thực email)
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password

# Stripe Payment (Test mode — dùng ngay)
STRIPE_SECRET_KEY=sk_test_your-stripe-secret-key
STRIPE_PUBLISHABLE_KEY=pk_test_your-stripe-publishable-key
STRIPE_WEBHOOK_SECRET=whsec_your-stripe-webhook-secret

# PayPal (Sandbox — dùng ngay)
PAYPAL_MODE=sandbox
PAYPAL_CLIENT_ID=your-paypal-client-id
PAYPAL_CLIENT_SECRET=your-paypal-client-secret
PAYPAL_BASE_URL=https://api-m.sandbox.paypal.com

# PayOS Payment (tuỳ chọn)
PAYOS_CLIENT_ID=your-payos-client-id
PAYOS_API_KEY=your-payos-api-key
PAYOS_CHECKSUM_KEY=your-payos-checksum-key

# Spring Profile
SPRING_PROFILES_ACTIVE=dev
```

#### 2.2 Build và chạy

```bash
cd backend-springboot

# Cài đặt dependencies và build
mvn clean install -DskipTests

# Chạy ứng dụng
mvn spring-boot:run
```

Backend sẽ chạy tại: **http://localhost:8081**

> **Lưu ý**: Hibernate sẽ tự động tạo các bảng trong database (ddl-auto: update).

---

### Bước 3: Chạy Frontend Next.js

#### 3.1 Cấu hình biến môi trường

Tạo file `frontend-springboot/.env.local`:

```env
NEXT_PUBLIC_API_URL=http://localhost:8081/api/v1
NEXT_PUBLIC_STRIPE_PUBLISHABLE_KEY=pk_test_your-stripe-publishable-key
NEXT_PUBLIC_PAYPAL_CLIENT_ID=your-paypal-client-id
```

#### 3.2 Cài đặt và chạy

```bash
cd frontend-springboot

# Cài đặt dependencies
npm install

# Chạy development server
npm run dev
```

Frontend sẽ chạy tại: **http://localhost:3001**

---

### Bước 4: Chạy ML Recommendation Service

#### 4.1 Tạo Python virtual environment

```bash
cd ml-recommendation-service

# Tạo virtual environment
python -m venv venv

# Activate (Windows)
venv\Scripts\activate

# Activate (macOS/Linux)
source venv/bin/activate

# Cài đặt dependencies
pip install -r requirements.txt
```

#### 4.2 Chạy service

```bash
python -m uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

ML Service sẽ chạy tại: **http://localhost:8000**

> **Lưu ý**: ML service kết nối trực tiếp đến cùng database PostgreSQL (`ecommerce_springboot`) và Redis.

---

### Bước 5: Seed Dữ Liệu

Sau khi backend đã chạy và tạo xong các bảng, seed dữ liệu mẫu:

```bash
# Seed dữ liệu chính (users, shops, products, orders, reviews...)
psql -h localhost -p 5432 -U postgres -d ecommerce_springboot -f backend-springboot/seed-data.sql

# Seed dữ liệu bổ sung (fix & thêm data)
psql -h localhost -p 5432 -U postgres -d ecommerce_springboot -f backend-springboot/seed-data-fix.sql
```

Hoặc nếu dùng Docker:
```bash
docker exec -i ecommerce-postgres psql -U postgres -d ecommerce_springboot < backend-springboot/seed-data.sql
docker exec -i ecommerce-postgres psql -U postgres -d ecommerce_springboot < backend-springboot/seed-data-fix.sql
```

---

### Bước 6: Train ML Models

Sau khi có dữ liệu (đặc biệt là reviews), train ML models:

```bash
# Gọi API train tất cả models
curl -X POST http://localhost:8000/api/v1/training/train \
  -H "Content-Type: application/json" \
  -d '{"model_type": "all"}'
```

Hoặc dùng Postman/browser truy cập Swagger UI tại `http://localhost:8000/docs`.

Sau khi train xong, ML service sẽ cung cấp:
- **User Recommendations**: Gợi ý sản phẩm cá nhân hoá
- **Similar Products**: Sản phẩm tương tự
- **Trending Products**: Sản phẩm đang thịnh hành

---

## Biến Môi Trường

### Backend (.env)

| Biến | Mô tả | Bắt buộc |
|------|--------|----------|
| `DB_NAME` | Tên database PostgreSQL | ✅ |
| `DB_USERNAME` | Username PostgreSQL | ✅ |
| `DB_PASSWORD` | Password PostgreSQL | ✅ |
| `REDIS_PASSWORD` | Password Redis (bỏ trống nếu không có) | ✅ |
| `JWT_SECRET` | Secret key cho JWT (≥256 bits) | ✅ |
| `GOOGLE_CLIENT_ID` | Google OAuth2 Client ID | ❌ |
| `GOOGLE_CLIENT_SECRET` | Google OAuth2 Client Secret | ❌ |
| `GITHUB_CLIENT_ID` | GitHub OAuth2 Client ID | ❌ |
| `GITHUB_CLIENT_SECRET` | GitHub OAuth2 Client Secret | ❌ |
| `MAIL_USERNAME` | Email để gửi verification | ❌ |
| `MAIL_PASSWORD` | App password của email | ❌ |
| `STRIPE_SECRET_KEY` | Stripe secret key (bắt đầu `sk_test_`) | ❌ |
| `STRIPE_PUBLISHABLE_KEY` | Stripe publishable key (bắt đầu `pk_test_`) | ❌ |
| `STRIPE_WEBHOOK_SECRET` | Stripe webhook secret (bắt đầu `whsec_`) | ❌ |
| `PAYPAL_MODE` | `sandbox` hoặc `live` | ❌ |
| `PAYPAL_CLIENT_ID` | PayPal OAuth2 Client ID | ❌ |
| `PAYPAL_CLIENT_SECRET` | PayPal OAuth2 Client Secret | ❌ |
| `PAYPAL_BASE_URL` | PayPal API URL (sandbox: `https://api-m.sandbox.paypal.com`) | ❌ |
| `PAYOS_CLIENT_ID` | PayOS Client ID | ❌ |
| `PAYOS_API_KEY` | PayOS API Key | ❌ |
| `PAYOS_CHECKSUM_KEY` | PayOS Checksum Key | ❌ |
| `SPRING_PROFILES_ACTIVE` | Spring profile (dev/prod) | ❌ |

### Frontend (.env.local)

| Biến | Mô tả | Bắt buộc |
|------|--------|----------|
| `NEXT_PUBLIC_API_URL` | URL của Backend API | ✅ |
| `NEXT_PUBLIC_STRIPE_PUBLISHABLE_KEY` | Stripe publishable key cho Stripe.js | ❌ |
| `NEXT_PUBLIC_PAYPAL_CLIENT_ID` | PayPal Client ID cho PayPal JS SDK | ❌ |

### ML Service

ML Service lấy config từ `app/config.py` với các giá trị mặc định. Có thể override bằng biến môi trường:

| Biến | Mặc Định | Mô tả |
|------|----------|--------|
| `DATABASE_URL` | `postgresql://postgres:postgres@localhost:5432/ecommerce_springboot` | PostgreSQL URL |
| `REDIS_URL` | `redis://localhost:6379/0` | Redis URL |
| `MODEL_STORAGE_PATH` | `./ml/models` | Thư mục lưu trained models |

---

## Tài Khoản Mặc Định

Sau khi seed dữ liệu, các tài khoản có sẵn:

### Admin
| Email | Password | Mô tả |
|-------|----------|--------|
| admin@ecommerce.com | Admin123! | Quản trị viên - truy cập tại `/admin` |

### Seller (Người bán)
| Email | Password | Shop | Mô tả |
|-------|----------|------|--------|
| seller1@ecommerce.com | Seller123! | TechWorld | Shop điện tử, ~8 sản phẩm |
| seller2@ecommerce.com | Seller123! | FashionHub | Shop thời trang |
| seller3@ecommerce.com | Seller123! | HomeDecor | Shop nội thất |
| seller4@ecommerce.com | Seller123! | SportZone | Shop thể thao |
| seller5@ecommerce.com | Seller123! | BookStore | Shop sách |

> Seller truy cập tại `/seller` → Dashboard, Sản phẩm, Đơn hàng, Đánh giá, Thống kê, Cài đặt shop

### Customer (Khách hàng)
| Email | Password | Mô tả |
|-------|----------|--------|
| customer1@gmail.com | Customer123! | Khách hàng mẫu 1 |
| customer2@gmail.com | Customer123! | Khách hàng mẫu 2 |
| customer3@gmail.com | Customer123! | Khách hàng mẫu 3 |
| ... | ... | ... |
| customer50@gmail.com | Customer123! | Khách hàng mẫu 50 |

> Customer truy cập tại trang chủ `/` → Mua sắm, Giỏ hàng, Đặt hàng, Đánh giá

---

## Luồng Quản Lý Đơn Hàng

### Sơ đồ trạng thái đơn hàng

```
PENDING (Chờ xác nhận)
   ├──→ CONFIRMED (Đã xác nhận)
   │       ├──→ PROCESSING (Đang xử lý) 
   │       │       ├──→ SHIPPED (Đã bàn giao vận chuyển)
   │       │       │       └──→ IN_TRANSIT (Đang vận chuyển)
   │       │       │               └──→ OUT_FOR_DELIVERY (Đang giao tới khách)
   │       │       │                       └──→ DELIVERED (Đã giao) ✅
   │       │       └──→ CANCELLED (Đã hủy) ❌
   │       └──→ CANCELLED (Đã hủy) ❌
   ├──→ CANCELLED (Đã hủy) ❌
   └──→ FAILED (Thất bại)
```

### Hướng dẫn xử lý đơn hàng (Seller)

Truy cập: **Đăng nhập bằng tài khoản seller** → **Seller Center** → **Đơn hàng**

| Bước | Trạng thái hiện tại | Hành động | Trạng thái mới |
|------|---------------------|-----------|-----------------|
| 1 | Chờ xác nhận | Bấm **"Xác nhận đơn"** | Đã xác nhận |
| 2 | Đã xác nhận | Bấm **"Bắt đầu xử lý"** | Đang xử lý |
| 3 | Đang xử lý | Bấm **"Bàn giao vận chuyển"** | Đã bàn giao vận chuyển |
| 4 | Đã bàn giao vận chuyển | Bấm **"Đang vận chuyển"** | Đang vận chuyển |
| 5 | Đang vận chuyển | Bấm **"Đang giao tới khách"** | Đang giao tới khách |
| 6 | Đang giao tới khách | Bấm **"Đã giao thành công"** | Đã giao ✅ |

> **Hủy đơn**: Ở bước 1-3, seller có thể bấm **"Hủy đơn"** để hủy đơn hàng.

### Hướng dẫn xử lý đơn hàng (Admin)

Truy cập: **Đăng nhập admin** → `/admin` → **Đơn hàng**

Admin có toàn quyền quản lý tất cả đơn hàng trong hệ thống, bao gồm tất cả thao tác của seller.

### API cập nhật trạng thái (nếu dùng Postman/Swagger)

```bash
# Cập nhật trạng thái đơn hàng
PUT /api/v1/orders/{orderId}/status?status=CONFIRMED

# Ví dụ: Xác nhận đơn hàng
PUT http://localhost:8081/api/v1/orders/abc-123/status?status=CONFIRMED

# Các giá trị status hợp lệ:
# CONFIRMED, PROCESSING, SHIPPED, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, CANCELLED
```

> **Lưu ý**: Cần gửi kèm JWT token trong header `Authorization: Bearer <token>`

---

## API Documentation

| Service | Swagger UI | API Docs |
|---------|-----------|----------|
| **Backend** | http://localhost:8081/swagger-ui.html | http://localhost:8081/v3/api-docs |
| **ML Service** | http://localhost:8000/docs | http://localhost:8000/redoc |

### Backend API Endpoints Chính

| Method | Endpoint | Mô tả |
|--------|----------|--------|
| POST | `/api/v1/auth/login` | Đăng nhập |
| POST | `/api/v1/auth/register` | Đăng ký |
| POST | `/api/v1/auth/refresh-token` | Refresh JWT token |
| GET | `/api/v1/products` | Danh sách sản phẩm |
| GET | `/api/v1/products/{id}` | Chi tiết sản phẩm |
| POST | `/api/v1/cart/items` | Thêm vào giỏ hàng |
| POST | `/api/v1/orders` | Tạo đơn hàng |
| GET | `/api/v1/orders` | Lịch sử đơn hàng |
| POST | `/api/v1/reviews` | Viết đánh giá |
| GET | `/actuator/health` | Health check |

### ML API Endpoints

| Method | Endpoint | Mô tả |
|--------|----------|--------|
| GET | `/api/v1/recommendations/user/{user_id}` | Gợi ý cho user |
| GET | `/api/v1/recommendations/similar/{product_id}` | Sản phẩm tương tự |
| GET | `/api/v1/recommendations/trending` | Sản phẩm trending |
| POST | `/api/v1/training/train` | Train models |
| GET | `/health` | Health check |

---

## Tính Năng Chính

### 🛒 E-Commerce Core
- Đăng ký/Đăng nhập (JWT + OAuth2 Google/GitHub)
- Quản lý sản phẩm (CRUD, hình ảnh, biến thể, danh mục)
- Giỏ hàng & Checkout
- Quản lý đơn hàng (trạng thái, tracking)
- Đánh giá & xếp hạng sản phẩm
- Tìm kiếm & lọc sản phẩm

### 💳 Thanh Toán (7 phương thức)
- COD (Thanh toán khi nhận hàng)
- Stripe
- Bank Transfer (Chuyển khoản)
- MoMo
- VNPay
- ZaloPay
- PayOS

### 🤖 ML Recommendations
- Gợi ý sản phẩm cá nhân hoá (SVD + NMF ensemble)
- Sản phẩm tương tự (Collaborative Filtering)
- Sản phẩm trending
- Auto-retrain với dữ liệu mới

### 👨‍💼 Admin Dashboard
- Thống kê doanh thu, đơn hàng, users
- Quản lý sản phẩm, danh mục, shops
- ML Insights & Recommendations

### 🏪 Seller Dashboard
- Quản lý shop & sản phẩm
- Quản lý đơn hàng
- Thống kê doanh thu

### 🔒 Bảo Mật
- JWT Authentication (Access + Refresh Token)
- OAuth2 Social Login
- BCrypt-12 password hashing
- Token Blacklist qua Redis
- Rate Limiting
- Account Lockout
- Email Verification

---

## Chạy Bằng Docker

### Chạy toàn bộ Backend + DB + Cache

```bash
cd backend-springboot
docker-compose up -d
```

Sẽ khởi động:
- PostgreSQL 16 (port 5432)
- Redis 7 (port 6379)
- Spring Boot App (port 8081)

### Chạy ML Service bằng Docker

```bash
cd ml-recommendation-service
docker-compose up -d
```

### Lưu ý khi dùng Docker
- Đảm bảo file `.env` đã được cấu hình đúng trước khi chạy docker-compose.
- Dữ liệu PostgreSQL được lưu trong Docker volume `postgres_data`.
- Để reset database, xoá volume: `docker-compose down -v`.

---

## Testing

### Backend - Unit Tests

```bash
cd backend-springboot
mvn test
```

### Frontend - Unit Tests

```bash
cd frontend-springboot
npm run test:unit
```

### Frontend - E2E Tests (Playwright)

```bash
cd frontend-springboot

# Cài Playwright browsers (lần đầu)
npx playwright install

# Chạy tests
npm run test:e2e
```

### Frontend - Type Check

```bash
cd frontend-springboot
npm run type-check
```

### ML Service - Tests

```bash
cd ml-recommendation-service

# Activate venv
venv\Scripts\activate

# Chạy tests
pytest

# Chạy với coverage
pytest --cov=app
```

---

## Thứ Tự Khởi Động Khuyến Nghị

1. **PostgreSQL** → `docker-compose up -d postgres`
2. **Redis** → `docker-compose up -d redis`
3. **Backend** → `mvn spring-boot:run`
4. **Seed Data** → chạy seed SQL files
5. **Frontend** → `npm run dev`
6. **ML Service** → `uvicorn app.main:app --port 8000`
7. **Train Models** → POST `/api/v1/training/train`

---

## Troubleshooting

| Vấn Đề | Giải Pháp |
|---------|-----------|
| Port đã được sử dụng | Tắt process đang dùng port hoặc thay đổi port trong config |
| Không kết nối được DB | Kiểm tra PostgreSQL đang chạy và thông tin kết nối đúng |
| Redis connection refused | Kiểm tra Redis đang chạy trên port 6379 |
| ML models chưa train | Gọi POST `/api/v1/training/train` với body `{"model_type": "all"}` |
| Frontend 404 API | Kiểm tra `NEXT_PUBLIC_API_URL` trong `.env.local` trỏ đúng backend |
| OAuth2 không hoạt động | Cấu hình đúng Client ID/Secret trong `.env` |
| Build failed (Maven) | Chạy `mvn clean install -DskipTests` để bỏ qua tests |
