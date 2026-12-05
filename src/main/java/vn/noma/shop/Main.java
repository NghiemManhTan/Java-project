package vn.noma.shop;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import vn.noma.shop.controller.AccountController;
import vn.noma.shop.controller.OrderController;
import vn.noma.shop.controller.ProductController;
import vn.noma.shop.controller.StockController;
import vn.noma.shop.dao.memory.InMemoryDatabase;
import vn.noma.shop.http.ApiServer;

/**
 * Điểm khởi động của tầng Controller.
 *
 * Cấu hình bằng biến môi trường (đều có giá trị mặc định):
 *   NOMA_HOST          mặc định 127.0.0.1 (đặt 0.0.0.0 nếu muốn máy khác trong nhóm gọi vào)
 *   NOMA_PORT          mặc định 8080
 *   NOMA_CORS_ORIGIN   các địa chỉ GUI được phép gọi, cách nhau bằng dấu phẩy (mặc định cổng Vite 5173)
 *   NOMA_ADMIN_EMAIL / NOMA_ADMIN_PASSWORD   tài khoản admin tạo lúc khởi động
 */
public final class Main {
    private Main() {}

    public static void main(String[] args) throws Exception {
        String host = env("NOMA_HOST", "127.0.0.1");
        int port = Integer.parseInt(env("NOMA_PORT", "8080"));
        Set<String> origins = new LinkedHashSet<>(Arrays.asList(
                env("NOMA_CORS_ORIGIN", "http://localhost:5173,http://127.0.0.1:5173").split("\\s*,\\s*")));
        String adminEmail = env("NOMA_ADMIN_EMAIL", "admin@noma.vn");
        String adminPassword = env("NOMA_ADMIN_PASSWORD", "admin123");

        // ===== TẦNG DATABASE =====
        // Hiện dùng bản trong bộ nhớ (dữ liệu mất khi tắt server). Khi bạn Database xong, thay các dòng này
        // bằng các class JDBC/PostgreSQL implement cùng interface (ProductDAO, StockDAO, OrderDAO, AccountDAO, ImportDAO).
        InMemoryDatabase db = InMemoryDatabase.seeded();

        AccountController accounts = new AccountController(db.accounts);
        ProductController products = new ProductController(db.products, db.stock);
        OrderController orders = new OrderController(db.orders, db.products, db.stock);
        StockController stock = new StockController(db.stock, db.products, db.imports);

        accounts.ensureAdmin("Admin", adminEmail, adminPassword);

        ApiServer server = new ApiServer(accounts, products, orders, stock, new ApiServer.Config(host, port, origins, true));
        server.start();
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));

        System.out.println("NOMA Controller is running at http://" + host + ":" + server.port() + "/api");
        System.out.println("Allowed GUI origins: " + origins);
        if (adminPassword.equals("admin123")) {
            System.out.println("[WARNING] Using the default admin password (" + adminEmail
                    + " / admin123). Set NOMA_ADMIN_PASSWORD before submitting or deploying.");
        }
    }

    private static String env(String key, String fallback) {
        String v = System.getenv(key);
        return v == null || v.isBlank() ? fallback : v;
    }
}
