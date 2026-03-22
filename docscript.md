# 📋 Hướng Dẫn Clone & Chạy Project E-Commerce (Spring Boot)

## Mục lục

- [Quick Start (TL;DR)](#quick-start-tldr)
- [1. Yêu cầu hệ thống](#1-yêu-cầu-hệ-thống)
- [2. Clone & Cấu hình file môi trường](#2-clone--cấu-hình-file-môi-trường)
- [3. Khởi chạy Infrastructure (Docker)](#3-khởi-chạy-infrastructure-docker)
- [4. Khởi chạy Backend (Spring Boot)](#4-khởi-chạy-backend-spring-boot)
- [5. Khởi chạy Frontend (Next.js)](#5-khởi-chạy-frontend-nextjs)
- [6. Dữ liệu tự động Seed](#6-dữ-liệu-tự-động-seed)
- [7. Tài khoản Test](#7-tài-khoản-test)
- [8. Thanh Toán (Stripe & PayPal)](#8-thanh-toán-stripe--paypal)
- [9. Chạy thêm SQL Seed (tuỳ chọn)](#9-chạy-thêm-sql-seed-tuỳ-chọn)
- [10. Data Scraper Service (tuỳ chọn)](#10-data-scraper-service-tuỳ-chọn)
- [11. ML Recommendation Service (tuỳ chọn)](#11-ml-recommendation-service-tuỳ-chọn)
- [12. Ports & URLs tổng hợp](#12-ports--urls-tổng-hợp)
- [13. Troubleshooting](#13-troubleshooting)

---

## Quick Start (TL;DR)

> Thực hiện **đúng thứ tự** dưới đây sau khi clone về. Backend sẽ **tự động seed toàn bộ data** khi khởi động lần đầu — không cần chạy SQL thủ công.

```bash
# ── BƯỚC 1: Clone repository ────────────────────────────────────────────────
git clone <repo-url>
cd ecommerce-springboot

# ── BƯỚC 2: Tạo file .env (xem Mục 2 để copy nội dung đầy đủ) ──────────────
# backend-springboot/.env
# frontend-springboot/.env.local

# ── BƯỚC 3: Start infrastructure ────────────────────────────────────────────
docker compose up -d postgres redis rabbitmq

# ── BƯỚC 4: Start backend (tự seed data lần đầu, mất ~2-4 phút) ────────────
cd backend-springboot
mvn spring-boot:run -DskipTests

# ── BƯỚC 5: Start frontend (terminal mới) ───────────────────────────────────
cd frontend-springboot
npm install
npm run dev

# ── BƯỚC 6: Mở browser ──────────────────────────────────────────────────────
# → http://localhost:3001
```

**Tài khoản test nhanh:**

| Role     | Email                      | Password      |
|----------|----------------------------|---------------|
| Admin    | `admin@ecommerce.com`      | `Admin123!`   |
| Seller   | `seller1@ecommerce.com`    | `Seller123!`  |
| Customer | `customer1@gmail.com`      | `Customer123!`|

---

## 1. Yêu cầu hệ thống

| Tool            | Version    | Ghi chú                        |
|-----------------|------------|--------------------------------|
| **Docker**      | 20+        | Docker Desktop (Windows/Mac)   |
| **Java JDK**    | 21+        | Cần cho Spring Boot            |
| **Maven**       | 3.9+       | Build backend                  |
| **Node.js**     | 18+        | Cần cho frontend Next.js       |
| **npm**         | 9+         | Package manager                |
| **Python**      | 3.11+      | (Tuỳ chọn) Scraper & ML       |

### Kiểm tra nhanh

```bash
java -version        # cần >= 21
mvn -version         # cần >= 3.9
node -v              # cần >= 18
docker -v            # cần >= 20
docker compose version
```

---

## 2. Clone & Cấu hình file môi trường

### 2.1 Clone repository

```bash
git clone <repo-url>
cd ecommerce-springboot
```

### 2.2 Tạo file `backend-springboot/.env`

> **Tất cả keys bên dưới là sandbox/test — dùng được ngay, không cần tạo tài khoản mới.**

Tạo file `backend-springboot/.env` với nội dung sau:

```env
# ─── Database ─────────────────────────────────────────────────────────────────
DB_NAME=ecommerce
DB_USERNAME=postgres
DB_PASSWORD=postgres

# ─── Redis ────────────────────────────────────────────────────────────────────
REDIS_PASSWORD=

# ─── JWT ──────────────────────────────────────────────────────────────────────
JWT_SECRET=myVeryLongSecretKeyForJWTTokenGenerationThatIsAtLeast256BitsLong2024

# ─── OAuth2 Google ────────────────────────────────────────────────────────────
GOOGLE_CLIENT_ID=your-google-client-id
GOOGLE_CLIENT_SECRET=your-google-client-secret

# ─── OAuth2 GitHub ────────────────────────────────────────────────────────────
GITHUB_CLIENT_ID=your-github-client-id
GITHUB_CLIENT_SECRET=your-github-client-secret

# ─── Email (Gmail SMTP) ── để trống nếu không cần gửi email ─────────────────
MAIL_USERNAME=
MAIL_PASSWORD=

# ─── Spring Profile ───────────────────────────────────────────────────────────
SPRING_PROFILES_ACTIVE=prod

# ─── Stripe (Test mode — dùng ngay) ──────────────────────────────────────────
STRIPE_SECRET_KEY=sk_test_your-stripe-secret-key
STRIPE_PUBLISHABLE_KEY=pk_test_your-stripe-publishable-key
STRIPE_WEBHOOK_SECRET=whsec_your-stripe-webhook-secret

# ─── PayPal (Sandbox — dùng ngay) ────────────────────────────────────────────
PAYPAL_MODE=sandbox
PAYPAL_CLIENT_ID=your-paypal-client-id
PAYPAL_CLIENT_SECRET=your-paypal-client-secret
PAYPAL_BASE_URL=https://api-m.sandbox.paypal.com

# ─── PayOS ────────────────────────────────────────────────────────────────────
PAYOS_CLIENT_ID=your-payos-client-id
PAYOS_API_KEY=your-payos-api-key
PAYOS_CHECKSUM_KEY=your-payos-checksum-key
```

### 2.3 Tạo file `frontend-springboot/.env.local`

```env
NEXT_PUBLIC_API_URL=http://localhost:8081/api/v1
NEXT_PUBLIC_STRIPE_PUBLISHABLE_KEY=pk_test_your-stripe-publishable-key
NEXT_PUBLIC_PAYPAL_CLIENT_ID=your-paypal-client-id
```

> **Lưu ý:** Luôn restart frontend sau khi thay đổi `.env.local` để biến môi trường có hiệu lực.

---

## 3. Khởi chạy Infrastructure (Docker)

### Bước 1: Start PostgreSQL + Redis + RabbitMQ

```bash
cd ecommerce-springboot
docker compose up -d postgres redis rabbitmq
```

### Kiểm tra containers đang chạy:

```bash
docker ps
```

Kết quả mong đợi:

| Container            | Port          | Mô tả                     |
|----------------------|---------------|----------------------------|
| `ecommerce-postgres` | `5432:5432`   | PostgreSQL 16              |
| `ecommerce-redis`    | `6379:6379`   | Redis 7 (cache)            |
| `ecommerce-rabbitmq` | `5672:5672`   | RabbitMQ (message queue)   |
|                      | `15672:15672` | RabbitMQ Management UI     |

### Thông tin kết nối Database:

```
Host:     localhost
Port:     5432
Database: ecommerce_springboot
Username: postgres
Password: postgres
```

### RabbitMQ Management UI:

```
URL:      http://localhost:15672
Username: guest
Password: guest
```

---

## 4. Khởi chạy Backend (Spring Boot)

> Đảm bảo đã tạo file `backend-springboot/.env` (Mục 2.2) trước khi chạy.

```bash
cd backend-springboot
mvn spring-boot:run -DskipTests
```

> ⏳ **Lần đầu chạy** sẽ mất **2-4 phút** để:
> 1. Download Maven dependencies
> 2. Compile ~414 source files
> 3. Hibernate auto-create database schema
> 4. **DataSeeder tự động seed toàn bộ data** (users, products, orders, reviews...)

Khi thấy dòng này thì backend đã sẵn sàng:

```
INFO  c.e.EcommerceApplication - Started EcommerceApplication in XXX seconds
```

Backend chạy tại: **http://localhost:8081**

### Kiểm tra health:

```bash
curl http://localhost:8081/actuator/health
# → {"status":"UP"}
```

### Swagger API Docs:

```
http://localhost:8081/swagger-ui.html
```

---

## 5. Khởi chạy Frontend (Next.js)

> Đảm bảo đã tạo file `frontend-springboot/.env.local` (Mục 2.3) trước khi chạy.

```bash
cd frontend-springboot
npm install        # Lần đầu mới clone
npm run dev        # Dev server
```

Frontend chạy tại: **http://localhost:3001**

> **Lưu ý:** Luôn restart frontend sau khi thay đổi `.env.local` để `NEXT_PUBLIC_*` vars có hiệu lực.

---

## 6. Dữ liệu tự động Seed

Khi Spring Boot khởi động **lần đầu** (bảng `users` trống), `DataSeeder` sẽ **tự động** tạo toàn bộ data — **không cần chạy SQL thủ công**.

### Thứ tự seed:

| # | Dữ liệu           | Số lượng          |
|---|--------------------|--------------------|
| 1 | Users              | 67 (2 admin + 15 seller + 50 customer) |
| 2 | Categories         | ~100 (12 parent + ~84 con)             |
| 3 | Brands             | 30                                      |
| 4 | Shops              | 15                                      |
| 5 | Products           | ~140-145                                |
| 6 | Product Images     | 2-5 ảnh/sản phẩm                       |
| 7 | Addresses          | 1-3 địa chỉ/customer                   |
| 8 | Orders             | 3-10 đơn/customer                       |
| 9 | Reviews            | 2-9 đánh giá/sản phẩm                  |
| 10| Coupons            | 12 (7 global + 5 shop)                  |
| 11| Banners            | 8                                        |
| 12| Blog Posts         | 10 bài viết                             |
| 13| Notifications      | 2-3/customer (20 customers đầu)         |
| 14| Wishlists          | 0-7 items/customer                      |

### 12 Category chính:

Electronics, Fashion, Home & Kitchen, Sports & Outdoors, Beauty & Health, Books & Stationery, Toys & Games, Automotive, Food & Beverages, Baby & Kids, Pet Supplies, Garden & Outdoor

### 30 Brands:

Apple, Samsung, Sony, Nike, Adidas, IKEA, Uniqlo, L'Oréal, Canon, Bosch, Dyson, Xiaomi, LG, Asus, Dell, Lenovo, Panasonic, Philips, Zara, H&M, Gucci, North Face, Puma, New Balance, JBL, Logitech, Intel, AMD, MSI, Razer

### 15 Shops:

TechWorld, FashionHub, HomeStyle, SportZone, BeautyBox, BookWorm, KiddieLand, AutoParts Plus, GourmetShop, BabyParadise, GadgetPro, StyleVault, GreenGarden, PetLovers, FitLife

> **Lưu ý:** DataSeeder kiểm tra bảng `users`. Nếu đã có data, nó bỏ qua seed. Muốn seed lại từ đầu → xem Mục 13 (Troubleshooting).

---

## 7. Tài khoản Test

### 👑 Admin

| Email                       | Password   | Role             |
|-----------------------------|------------|------------------|
| `admin@ecommerce.com`      | `Admin123!`| ROLE_ADMIN       |
| `superadmin@ecommerce.com` | `Admin123!`| ROLE_SUPER_ADMIN |

### 🏪 Seller (15 tài khoản)

| Email                        | Password     | Tên          | Shop         |
|------------------------------|--------------|--------------|--------------|
| `seller1@ecommerce.com`     | `Seller123!` | Nguyen Van A | TechWorld    |
| `seller2@ecommerce.com`     | `Seller123!` | Tran Thi B   | FashionHub   |
| `seller3@ecommerce.com`     | `Seller123!` | Le Van C     | HomeStyle    |
| `seller4@ecommerce.com`     | `Seller123!` | Pham Minh D  | SportZone    |
| `seller5@ecommerce.com`     | `Seller123!` | Hoang Duc E  | BeautyBox    |
| `seller6@ecommerce.com`     | `Seller123!` | Vu Thi F     | BookWorm     |
| `seller7@ecommerce.com`     | `Seller123!` | Dang Van G   | KiddieLand   |
| `seller8@ecommerce.com`     | `Seller123!` | Bui Thi H    | AutoParts Plus|
| `seller9@ecommerce.com`     | `Seller123!` | Do Quoc I    | GourmetShop  |
| `seller10@ecommerce.com`    | `Seller123!` | Ngo Thi J    | BabyParadise |
| `seller11@ecommerce.com`    | `Seller123!` | Dinh Van K   | GadgetPro    |
| `seller12@ecommerce.com`    | `Seller123!` | Ly Thi L     | StyleVault   |
| `seller13@ecommerce.com`    | `Seller123!` | Truong Van M | GreenGarden  |
| `seller14@ecommerce.com`    | `Seller123!` | Cao Thi N    | PetLovers    |
| `seller15@ecommerce.com`    | `Seller123!` | Duong Van O  | FitLife      |

### 👤 Customer (50 tài khoản)

| Email Pattern          | Password       | Ghi chú                    |
|------------------------|----------------|-----------------------------|
| `customer1@gmail.com`  | `Customer123!` | Minh Nguyen                 |
| `customer2@gmail.com`  | `Customer123!` | Lan Tran                    |
| ...                    | ...            | ...                         |
| `customer50@gmail.com` | `Customer123!` | Giang Trieu                 |

> Tất cả tài khoản đã được verify. Password mã hoá BCrypt-12.

---

## 8. Thanh Toán (Stripe & PayPal)

Project tích hợp **Stripe** và **PayPal** ở chế độ sandbox/test — có thể test ngay không cần tài khoản thật.

### 8.1 Stripe — Test Cards

Tại trang thanh toán Stripe, nhập các thẻ test sau:

| Tình huống               | Card Number           | Expiry            | CVC |
|--------------------------|-----------------------|-------------------|-----|
| ✅ Thanh toán thành công  | `4242 4242 4242 4242` | Bất kỳ tương lai  | Bất kỳ 3 số |
| ❌ Thẻ bị từ chối         | `4000 0000 0000 0002` | Bất kỳ            | Bất kỳ |
| 🔐 Yêu cầu 3D Secure      | `4000 0025 0000 3155` | Bất kỳ            | Bất kỳ |
| 💳 Insufficient funds     | `4000 0000 0000 9995` | Bất kỳ            | Bất kỳ |

> Nhập zip/postal code bất kỳ (ví dụ `10000`). Chọn Country = Vietnam hoặc bất kỳ.

### 8.2 PayPal — Sandbox

Khi click nút PayPal, popup `sandbox.paypal.com` sẽ mở ra:

- **Cách nhanh nhất**: Click **"Pay with Debit or Credit Card"** trong popup → nhập thẻ test:
  ```
  Card:   4111 1111 1111 1111
  Expiry: 12/2030
  CVV:    123
  ```
- **Đăng nhập tài khoản sandbox**: Tạo buyer account tại [developer.paypal.com](https://developer.paypal.com) → **Sandbox > Accounts**

### 8.3 Luồng thanh toán

```
Thêm sản phẩm vào giỏ
    → /checkout  (chọn địa chỉ, vận chuyển, phương thức thanh toán)
        → Đặt hàng
            ├── COD: hoàn thành ngay
            ├── STRIPE: redirect → /checkout/payment?method=STRIPE
            │       → nhập card → "Thanh toán X đ" → thành công
            └── PAYPAL: redirect → /checkout/payment?method=PAYPAL
                    → PayPal buttons → popup sandbox → approve → thành công
```

---

## 9. Chạy thêm SQL Seed (tuỳ chọn)

DataSeeder đã tạo đủ data để dev. Các SQL file dưới đây chỉ cần khi muốn thêm sản phẩm scraped từ Shopee/Tiki hoặc reset.

### File SQL có sẵn:

| File                            | Mục đích                                                |
|---------------------------------|---------------------------------------------------------|
| `seed-data.sql`                 | Seed thêm shipping methods, order items cho ML testing  |
| `seed-data-fix.sql`            | Fix data cho ML (order items, cart, payments)            |
| `seed-scraped-data.sql`        | Thêm sản phẩm Shopee/Tiki (có tiếng Việt)              |
| `reseed-scraped-products.sql`  | **Full reseed** - xoá sạch products và tạo lại từ đầu  |
| `fix-names-images.sql`         | Fix tên sản phẩm (thêm dấu) và fix ảnh                 |

### Cách chạy SQL:

```bash
# Kết nối vào PostgreSQL container
docker exec -it ecommerce-postgres psql -U postgres -d ecommerce_springboot

# Hoặc chạy file SQL:
docker exec -i ecommerce-postgres psql -U postgres -d ecommerce_springboot < backend-springboot/seed-data.sql
```

> ⚠️ **Lưu ý encoding:** Khi chạy SQL có tiếng Việt (dấu) trên Windows PowerShell, dùng Python thay vì pipe trực tiếp để tránh lỗi mất dấu:
>
> ```bash
> pip install psycopg2-binary
> python -c "
> import psycopg2
> conn = psycopg2.connect(host='localhost', port=5432, dbname='ecommerce_springboot', user='postgres', password='postgres')
> conn.set_client_encoding('UTF8')
> cur = conn.cursor()
> with open('backend-springboot/seed-data.sql', 'r', encoding='utf-8') as f:
>     cur.execute(f.read())
> conn.commit()
> conn.close()
> "
> ```

---

## 10. Data Scraper Service (tuỳ chọn)

Service thu thập sản phẩm từ Tiki/Shopee và đẩy qua RabbitMQ → Spring Boot consumer → PostgreSQL.

### Cài đặt:

```bash
cd data-scraper-service
pip install -r requirements.txt
```

### Chạy:

```bash
uvicorn main:app --host 0.0.0.0 --port 8002 --reload
```

> API docs: http://localhost:8002/docs

### Hoặc chạy qua Docker:

```bash
docker compose up -d data-scraper
```

### Cấu hình:

Xem file `data-scraper-service/config.py`:
- RabbitMQ: `localhost:5672` (guest/guest)
- Queue: `scraper.products`
- Tiki API: hoạt động bình thường
- Shopee API: bị chặn 403, sử dụng fallback data

---

---

## 11. ML Recommendation Service (tuỳ chọn)

Service gợi ý sản phẩm dùng Machine Learning (SVD + NMF ensemble).

### Cài đặt:

```bash
cd ml-recommendation-service

# Tạo virtual environment (khuyến nghị)
python -m venv venv
venv\Scripts\activate      # Windows
# source venv/bin/activate  # macOS/Linux

pip install -r requirements.txt
```

### Chạy:

```bash
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

API docs: **http://localhost:8000/docs**

### Train models (sau khi có đủ review data):

```bash
curl -X POST http://localhost:8000/api/v1/training/train \
  -H "Content-Type: application/json" \
  -d '{"model_type": "all"}'
```

### Hoặc qua Docker:

```bash
docker compose -f ml-recommendation-service/docker-compose.yml up -d
```

---

## 12. Ports & URLs tổng hợp

| Service              | URL                                    | Ghi chú                   |
|----------------------|----------------------------------------|---------------------------|
| Frontend             | http://localhost:3001                  | Next.js dev server        |
| Backend API          | http://localhost:8081                  | Spring Boot               |
| Swagger UI           | http://localhost:8081/swagger-ui.html  | API docs                  |
| Health Check         | http://localhost:8081/actuator/health  | Backend status            |
| Admin Dashboard      | http://localhost:3001/admin            | Cần login admin           |
| Seller Dashboard     | http://localhost:3001/seller/dashboard | Cần login seller          |
| PostgreSQL           | localhost:5432                         | DB `ecommerce_springboot` |
| Redis                | localhost:6379                         | Cache                     |
| RabbitMQ             | localhost:5672                         | Message queue             |
| RabbitMQ Management  | http://localhost:15672                 | UI (guest/guest)          |
| Data Scraper         | http://localhost:8002                  | (tuỳ chọn)               |
| ML Service           | http://localhost:8000                  | (tuỳ chọn)               |

---

## 13. Troubleshooting

### ❌ Backend không start — lỗi "Connection refused" đến PostgreSQL

```bash
# Kiểm tra container đang chạy
docker ps | findstr postgres

# Nếu không có, start lại
docker compose up -d postgres redis rabbitmq
```

### ❌ Backend lỗi `Table not found` hoặc schema sai

```bash
# Restart với database fresh (xoá volume)
docker compose down -v
docker compose up -d postgres redis rabbitmq
# Sau đó restart backend — Hibernate sẽ tạo lại schema
```

### ❌ DataSeeder không chạy (database đã có data từ lần trước)

```bash
# Xoá toàn bộ data, giữ schema
docker exec -it ecommerce-postgres psql -U postgres -d ecommerce_springboot -c "
DO \$\$ DECLARE r RECORD;
BEGIN
  FOR r IN (SELECT tablename FROM pg_tables WHERE schemaname = 'public') LOOP
    EXECUTE 'TRUNCATE TABLE ' || quote_ident(r.tablename) || ' CASCADE';
  END LOOP;
END \$\$;"
# Sau đó restart backend — DataSeeder sẽ chạy lại
```

### ❌ Frontend không giao tiếp được với backend (lỗi CORS hoặc 404 API)

- Kiểm tra `frontend-springboot/.env.local` có `NEXT_PUBLIC_API_URL=http://localhost:8081/api/v1`
- Restart frontend sau khi sửa `.env.local`
- Kiểm tra backend đang chạy: `curl http://localhost:8081/actuator/health`

### ❌ Stripe payment lỗi "Invalid API key"

- Kiểm tra `backend-springboot/.env` có `STRIPE_SECRET_KEY` bắt đầu bằng `sk_test_`
- Kiểm tra `frontend-springboot/.env.local` có `NEXT_PUBLIC_STRIPE_PUBLISHABLE_KEY` bắt đầu bằng `pk_test_`
- Restart backend và frontend sau khi sửa env files

### ❌ PayPal không load buttons

- Kiểm tra `frontend-springboot/.env.local` có `NEXT_PUBLIC_PAYPAL_CLIENT_ID` (không phải `sb`)
- Restart frontend sau khi sửa `.env.local`
- Kiểm tra console browser không có lỗi về client ID

### ❌ Product tên bị mất dấu tiếng Việt (dấu `?` thay dấu `ắ, ế`)

Nguyên nhân: PowerShell pipe mất encoding UTF-8 khi chạy SQL qua Docker.  
**Giải pháp:** Dùng Python psycopg2 như hướng dẫn ở Mục 9.

### ❌ Port bị conflict

```bash
# Windows: tìm process đang dùng port
netstat -ano | findstr :8081
netstat -ano | findstr :3001
netstat -ano | findstr :5432

# Kill process theo PID
taskkill /PID <PID> /F
```

### ❌ Maven build failed

```bash
cd backend-springboot
mvn clean install -DskipTests

# Kiểm tra Java version
java -version  # phải là 21+
```

### ❌ npm install failed (peer dependency conflict)

```bash
cd frontend-springboot
npm install --legacy-peer-deps
```

