# Mushroom Homestay Backend

Hệ thống backend cho website đặt phòng homestay Mushroom được xây dựng với Spring Boot.

## Tính năng chính

### Xác thực & Phân quyền
- Đăng ký, đăng nhập với JWT
- Phân quyền Admin/User
- Refresh token

### Quản lý phòng
- CRUD phòng (Admin)
- Tìm kiếm phòng có sẵn theo ngày, số khách
- Lọc theo loại phòng, giá
- Đánh giá và review phòng

### Đặt phòng
- Tạo booking với validation ngày
- Quản lý trạng thái booking
- Hủy booking
- Tính toán giá tự động

### Hệ thống điểm thưởng
- Tích điểm tự động khi hoàn thành booking
- Sử dụng điểm để giảm giá
- Lịch sử giao dịch điểm

### WebSocket
- Cập nhật real-time cho booking mới
- Thông báo thay đổi trạng thái booking
- Cập nhật tình trạng phòng

### Dashboard Admin
- Thống kê tổng quan
- Quản lý users, rooms, bookings
- Kiểm duyệt reviews

## Công nghệ sử dụng

- **Spring Boot 3.2.5** - Framework chính
- **Spring Security** - Bảo mật và JWT
- **Spring Data JPA** - ORM
- **PostgreSQL** - Database
- **WebSocket** - Real-time communication
- **MapStruct** - Object mapping
- **Lombok** - Giảm boilerplate code
- **Validation** - Validation dữ liệu

## Cấu trúc dự án

```
src/main/java/com/mushroom/homestay/
├── config/          # Cấu hình Spring
├── controller/      # REST Controllers
│   ├── admin/       # Admin endpoints
│   └── client/      # Client endpoints
├── dto/             # Data Transfer Objects
│   ├── request/     # Request DTOs
│   └── response/    # Response DTOs
├── entity/          # JPA Entities
├── enums/           # Enums
├── exception/       # Exception handling
├── mapper/          # MapStruct mappers
├── repository/      # JPA Repositories
├── security/        # Security configuration
├── service/         # Business logic
│   └── impl/        # Service implementations
├── util/            # Utilities
└── websocket/       # WebSocket services
```

## API Endpoints

### Authentication
- `POST /api/auth/register` - Đăng ký
- `POST /api/auth/login` - Đăng nhập
- `POST /api/auth/refresh` - Refresh token
- `POST /api/auth/logout` - Đăng xuất

### Client APIs
- `GET /api/client/rooms` - Danh sách phòng
- `GET /api/client/rooms/search` - Tìm kiếm phòng
- `POST /api/client/bookings` - Tạo booking
- `GET /api/client/bookings` - Booking của user
- `POST /api/client/reviews` - Tạo review
- `GET /api/client/profile` - Thông tin profile

### Admin APIs
- `GET /api/admin/dashboard/stats` - Thống kê
- `POST /api/admin/rooms` - Tạo phòng
- `PUT /api/admin/rooms/{id}` - Cập nhật phòng
- `GET /api/admin/bookings` - Tất cả booking
- `PUT /api/admin/bookings/{id}/status` - Cập nhật trạng thái
- `GET /api/admin/users` - Quản lý users

## Cài đặt và chạy

### Yêu cầu
- Java 17+
- Maven 3.6+
- Docker (chỉ cho database)

### Cách 1: Sử dụng scripts (Khuyến nghị)

#### Windows:
```bash
# Khởi động database
scripts\start-database.bat

# Chạy backend (profile dev)
scripts\run-backend.bat

# Chạy backend với profile khác
scripts\run-backend.bat prod

# Dừng database
scripts\stop-database.bat
```

#### Linux/Mac:
```bash
# Cấp quyền thực thi
chmod +x scripts/*.sh

# Khởi động database
./scripts/start-database.sh

# Chạy backend (profile dev)
./scripts/run-backend.sh

# Chạy backend với profile khác
./scripts/run-backend.sh prod

# Dừng database
./scripts/stop-database.sh
```

### Cách 2: Chạy thủ công

#### 1. Khởi động PostgreSQL Database
```bash
docker run -d \
  --name mushroom-postgres \
  -e POSTGRES_DB=mushroom_homestay \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  -v mushroom_postgres_data:/var/lib/postgresql/data \
  postgres:15-alpine
```

#### 2. Chạy Backend
```bash
# Development
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Production
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

### Cấu hình database
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/mushroom_homestay
    username: postgres
    password: postgres
```

### Configuration Properties
Dự án sử dụng `@ConfigurationProperties` để type-safe configuration:

- **CorsProperties**: Cấu hình CORS với `app.cors.*`
- **MushroomHomestayProperties**: Cấu hình business logic với `mushroom.homestay.*`

### Test Configuration
```bash
# Test configuration loading
./scripts/test-config.sh   # Linux/Mac
scripts\test-config.bat    # Windows
```

### Profiles
- **default**: Cấu hình cơ bản cho development
- **dev**: Development với database riêng và logging debug
- **prod**: Production với environment variables và connection pooling
- **test**: Test với H2 in-memory database

### Tài khoản mặc định
- **Admin**: admin@mushroom.com / admin123

### URLs
- **Backend API**: http://localhost:8080
- **Health Check**: http://localhost:8080/actuator/health
- **API Documentation**: Xem phần API Endpoints bên dưới

## Quản lý Database

### Kết nối database
```bash
# Sử dụng psql
docker exec -it mushroom-postgres psql -U postgres -d mushroom_homestay

# Hoặc sử dụng GUI tools với thông tin:
# Host: localhost
# Port: 5432
# Database: mushroom_homestay
# Username: postgres
# Password: postgres
```

### Backup & Restore
```bash
# Backup
docker exec mushroom-postgres pg_dump -U postgres mushroom_homestay > backup.sql

# Restore
docker exec -i mushroom-postgres psql -U postgres mushroom_homestay < backup.sql
```

### Reset Database
```bash
# Dừng và xóa container
docker stop mushroom-postgres
docker rm mushroom-postgres

# Xóa volume (mất dữ liệu)
docker volume rm mushroom_postgres_data

# Khởi động lại
./scripts/start-database.sh
```

## WebSocket Endpoints

- `/ws` - WebSocket connection
- `/topic/bookings/new` - Booking mới
- `/topic/bookings/status/{id}` - Thay đổi trạng thái
- `/topic/user/{userId}/bookings` - Booking của user
- `/topic/admin/bookings` - Admin notifications

## Hệ thống điểm thưởng

- **Tích điểm**: 1 điểm / 10,000 VND
- **Sử dụng điểm**: 100 điểm = 10,000 VND giảm giá
- **Điều kiện**: Chỉ tích điểm khi check-out thành công

## Validation Rules

### User Registration
- Email: Valid format, unique
- Password: Min 6 characters
- Phone: Vietnamese format (+84 hoặc 0)

### Booking
- Check-in: Hôm nay hoặc tương lai
- Check-out: Sau check-in
- Guests: 1-20 người
- Room capacity: Đủ chỗ cho số khách

### Room
- Room number: Unique
- Price: > 0
- Capacity: >= 1

## Error Handling

Tất cả API trả về format chuẩn:
```json
{
  "success": true/false,
  "message": "Message",
  "data": {},
  "timestamp": "2024-01-01T00:00:00"
}
```

## Security

- JWT với access token (24h) và refresh token (7 ngày)
- CORS configuration
- Role-based access control
- Password encryption với BCrypt
- Request validation

## Monitoring & Logging

- Structured logging với Logback
- Exception tracking
- Performance monitoring
- Database query logging (dev mode)