# NOMA Shop – tầng Controller (Java)

Tầng giữa của mô hình 3-tier: **GUI (React) ⇄ Controller (project này) ⇄ Database (PostgreSQL, bạn Database)**.
Không dùng Spring Boot, không dùng ORM, không có thư viện ngoài: chỉ JDK 17+ (HTTP bằng `com.sun.net.httpserver`, JSON và băm mật khẩu tự cài).

## Cấu trúc
```
src/main/java/vn/noma/shop/
  model/        dữ liệu (Product, Order, Account, ...)
  dao/          5 interface hợp đồng với tầng Database  (+ dao/memory: bản trong bộ nhớ để chạy/test)
  controller/   LOGIC NGHIỆP VỤ: AccountController, ProductController, OrderController, StockController
  http/         tầng HTTP/JSON (ApiServer, Json) – không chứa logic nghiệp vụ
  Main.java     khởi động server
src/test/java/vn/noma/shop/ControllerTests.java   52 test (tự chạy, không cần JUnit)
docs/API.md  docs/DAO-CONTRACT.md
```
Chức năng: 1 xem/tìm/lọc/sắp xếp sản phẩm · 2 chi tiết + tồn kho · 3 giỏ hàng (báo giá) · 4 đặt hàng · 5 đăng ký/đăng nhập · 6 đơn của tôi · 7 hủy đơn · 8 quản lý đơn (admin) · 9 tồn kho · 10 nhập hàng · 11 lịch sử nhập hàng.

## Build, test, chạy (cần JDK 17 trở lên)

Linux / macOS:
```bash
mkdir -p out && javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out vn.noma.shop.ControllerTests      # chạy test, in "52 passed, 0 failed"
java -cp out vn.noma.shop.Main                 # chạy server tại http://127.0.0.1:8080/api
```
Windows PowerShell:
```powershell
mkdir out -Force
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out vn.noma.shop.ControllerTests
java -cp out vn.noma.shop.Main
```
IntelliJ IDEA: mở thư mục, chuột phải `src/main/java` → *Mark Directory as → Sources Root*, `src/test/java` → *Test Sources Root*, rồi chạy `Main` hoặc `ControllerTests`.

## Cấu hình (biến môi trường, đều có mặc định)
| Biến | Mặc định | Ý nghĩa |
|---|---|---|
| `NOMA_HOST` | `127.0.0.1` | đặt `0.0.0.0` nếu máy khác trong nhóm cần gọi vào |
| `NOMA_PORT` | `8080` | cổng |
| `NOMA_CORS_ORIGIN` | `http://localhost:5173,http://127.0.0.1:5173` | địa chỉ GUI được phép gọi (cổng mặc định của Vite) |
| `NOMA_ADMIN_EMAIL` / `NOMA_ADMIN_PASSWORD` | `admin@noma.vn` / `admin123` | tài khoản admin tạo lúc khởi động. **Đổi mật khẩu trước khi nộp.** |

## Nối với PostgreSQL (việc của bạn Database)
Hiện `Main` dùng `InMemoryDatabase` (dữ liệu mất khi tắt server). Khi có các class JDBC implement 5 interface trong `dao/`, thay đúng khối "TẦNG DATABASE" trong `Main.java`. Xem `docs/DAO-CONTRACT.md`.

## Bảo mật đã làm
Mật khẩu băm PBKDF2 + salt · token ngẫu nhiên 256-bit, hết hạn 8 giờ · quyền admin kiểm tra ở server cho mọi API admin · giá/tổng tiền/khách luôn do server quyết định · chống đặt trùng (`requestId`) · trừ kho nguyên tử chống bán quá số lượng · khóa tạm khi đăng nhập sai nhiều · giới hạn kích thước body · CORS chỉ cho địa chỉ GUI khai báo.

## Giới hạn hiện tại (nên biết)
- Phiên đăng nhập lưu trong bộ nhớ server: khởi động lại server thì mọi người phải đăng nhập lại.
- Chưa có HTTPS (chạy cục bộ/đồ án); chưa có đổi/quên mật khẩu, quản lý sản phẩm/khách hàng/nhân viên vì GUI hiện cũng chưa có các màn hình này.
- Thanh toán `bank`/`wallet` chỉ được ghi nhận là phương thức, chưa có luồng thanh toán thật.
