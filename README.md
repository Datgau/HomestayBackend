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
- PostgreSQL
- Maven

### Cấu hình database
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/mushroom_homestay
spring.datasource.username=postgres
spring.datasource.password=postgres
```

### Chạy ứng dụng
```bash
mvn spring-boot:run
```

### Tài khoản mặc định
- **Admin**: admin@mushroom.com / admin123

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