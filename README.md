# NOMA Shop – tầng Controller (Java)

Tầng giữa của mô hình 3-tier: **GUI (React) ⇄ Controller (project này) ⇄ Database (PostgreSQL, bạn Database)**.
Không dùng Spring Boot, không dùng ORM, không có thư viện ngoài: chỉ JDK 17+ (HTTP bằng `com.sun.net.httpserver`, JSON và băm mật khẩu tự cài).

## Cấu trúc
```
src/main/java/vn/noma/shop/
  model/        dữ liệu (Product, Order, Account, ...)
  dao/          5 interface hợp đồng với tầng Database
  dao/postgres/ 5 class JDBC/PostgreSQL implement hợp đồng DAO (+ PostgresDatabase)
  dao/memory/   bản trong bộ nhớ để chạy test / chạy thử khi chưa có PostgreSQL
  controller/   LOGIC NGHIỆP VỤ: AccountController, ProductController, OrderController, StockController
  http/         tầng HTTP/JSON (ApiServer, Json) – không chứa logic nghiệp vụ
  Main.java     khởi động server
src/test/java/vn/noma/shop/ControllerTests.java   52 test (tự chạy, không cần JUnit)
docs/API.md
../database/schema.sql       tạo bảng và sequence cho PostgreSQL
../database/seed.sql         nạp 8 sản phẩm mẫu và tồn kho ban đầu
../database/DAO-CONTRACT.md  hợp đồng giữa Controller và Database
```
Chức năng: 1 xem/tìm/lọc/sắp xếp sản phẩm · 2 chi tiết + tồn kho · 3 giỏ hàng (báo giá) · 4 đặt hàng · 5 đăng ký/đăng nhập · 6 đơn của tôi · 7 hủy đơn · 8 quản lý đơn (admin) · 9 tồn kho · 10 nhập hàng · 11 lịch sử nhập hàng.

## Build, test, chạy (cần JDK 17 trở lên + PostgreSQL JDBC driver `.jar` đặt trong `lib/`)

1. Tạo database `noma_shop` trên PostgreSQL và chạy lần lượt `../database/schema.sql`, rồi `../database/seed.sql`.
2. Tải `postgresql-42.x.x.jar` vào thư mục `lib/`.
3. Build & chạy:

Linux / macOS:
```bash
mkdir -p out && javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out vn.noma.shop.ControllerTests      # chạy test, in "52 passed, 0 failed"
java -cp "out:lib/*" vn.noma.shop.Main         # chạy server tại http://127.0.0.1:8080/api
```
Windows PowerShell:
```powershell
mkdir out -Force
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out vn.noma.shop.ControllerTests
java -cp "out;lib/*" vn.noma.shop.Main
```
IntelliJ IDEA: mở thư mục, chuột phải `src/main/java` → *Mark Directory as → Sources Root*, `src/test/java` → *Test Sources Root*, thêm `lib/postgresql-*.jar` vào *Project Structure → Libraries*, rồi chạy `Main` hoặc `ControllerTests`.

## Cấu hình (biến môi trường, đều có mặc định)
| Biến | Mặc định | Ý nghĩa |
|---|---|---|
| `NOMA_HOST` | `127.0.0.1` | đặt `0.0.0.0` nếu máy khác trong nhóm cần gọi vào |
| `NOMA_PORT` | `8080` | cổng |
| `NOMA_CORS_ORIGIN` | `http://localhost:5173,http://127.0.0.1:5173,http://localhost:8443,http://127.0.0.1:8443` | địa chỉ GUI được phép gọi |
| `NOMA_ADMIN_EMAIL` / `NOMA_ADMIN_PASSWORD` | `admin@noma.vn` / `admin123` | tài khoản admin tạo lúc khởi động. **Đổi mật khẩu trước khi nộp.** |
| `NOMA_DB_MODE` | `postgres` | `postgres` (dùng PostgreSQL) hoặc `memory` (dùng RAM để test nhanh không cần DB) |
| `NOMA_DB_URL` | `jdbc:postgresql://127.0.0.1:5432/noma_shop` | chuỗi kết nối PostgreSQL |
| `NOMA_DB_USER` / `NOMA_DB_PASSWORD` | `postgres` / *(rỗng)* | tài khoản đăng nhập PostgreSQL |

## Kết nối Database (PostgreSQL)
`Main` mặc định kết nối PostgreSQL qua `PostgresDatabase.fromEnv()` với 5 class JDBC trong `dao/postgres/` (xem `../database/DAO-CONTRACT.md`). Khi cần chạy thử nhanh không có PostgreSQL, đặt `NOMA_DB_MODE=memory`.

## Bảo mật đã làm
Mật khẩu băm PBKDF2 + salt · token ngẫu nhiên 256-bit, hết hạn 8 giờ · quyền admin kiểm tra ở server cho mọi API admin · giá/tổng tiền/khách luôn do server quyết định · chống đặt trùng (`requestId`) · trừ kho nguyên tử chống bán quá số lượng · khóa tạm khi đăng nhập sai nhiều · giới hạn kích thước body · CORS chỉ cho địa chỉ GUI khai báo.

## Giới hạn hiện tại (nên biết)
- Phiên đăng nhập lưu trong bộ nhớ server: khởi động lại server thì mọi người phải đăng nhập lại.
- Chưa có HTTPS (chạy cục bộ/đồ án); chưa có đổi/quên mật khẩu, quản lý sản phẩm/khách hàng/nhân viên vì GUI hiện cũng chưa có các màn hình này.
- Thanh toán `bank`/`wallet` chỉ được ghi nhận là phương thức, chưa có luồng thanh toán thật.
