# BÁO CÁO HACKATHON AI - DE 001

**Thông tin sinh viên:**
- **Họ và tên:** Nguyễn Tuấn Nhựt
- **Mã số sinh viên:** RE609
- **Thư mục dự án:** `RE609_NguyenTuanNhut_Hackathon_AI_DE_001`

---

## PHẦN 1: TÁI CẤU TRÚC MÃ NGUỒN (OrderService)

### 1. Mục tiêu kỹ thuật
- **Nguyên lý Open/Closed Principle (OCP)**: Tách các thành phần có tính chất thường xuyên thay đổi hoặc mở rộng (Voucher/Giảm giá, Cổng thanh toán, Kênh thông báo) ra khỏi luồng xử lý chính của lớp [OrderService](file:///d:/RE609_NguyenTuanNhut_Hackathon_AI_DE_001/src/refactoring/OrderService.java).
- **Strategy Pattern & Factory Pattern**:
  - Triển khai [VoucherDiscountStrategy](file:///d:/RE609_NguyenTuanNhut_Hackathon_AI_DE_001/src/refactoring/discount/VoucherDiscountStrategy.java) cùng Factory để động hóa việc áp dụng voucher mà không sửa code lõi khi có mã mới.
  - Triển khai [PaymentStrategy](file:///d:/RE609_NguyenTuanNhut_Hackathon_AI_DE_001/src/refactoring/payment/PaymentStrategy.java) cùng Factory để dễ dàng tích hợp thêm các ví điện tử mới (như ZaloPay, ApplePay) bằng cách thêm class mới kế thừa mà không chạm vào service cốt lõi.
- **Single Responsibility Principle (SRP) & Dependency Injection (DI)**:
  - Tách kênh gửi thông báo thành interface độc lập [NotificationService](file:///d:/RE609_NguyenTuanNhut_Hackathon_AI_DE_001/src/refactoring/notification/NotificationService.java) (hỗ trợ Email, SMS).
  - Sử dụng Constructor Injection trong [OrderService](file:///d:/RE609_NguyenTuanNhut_Hackathon_AI_DE_001/src/refactoring/OrderService.java) để nhận các Factory và Service phụ thuộc, nâng cao tính dễ kiểm thử (Unit Test) thông qua Mocking.
- **Information Expert (GRASP)**: Đưa phương thức tính tổng tiền về lớp [Cart](file:///d:/RE609_NguyenTuanNhut_Hackathon_AI_DE_001/src/refactoring/Cart.java) vì đây là lớp nắm rõ thông tin về danh sách các sản phẩm và số lượng nhất.

### 2. Lịch sử Prompt (Prompt Chain)
- **Prompt 1 (Phân tích Code cũ & Đề xuất Kiến trúc):**
  > "Hãy phân tích đoạn mã nguồn lớp `OrderService` dưới đây. Chỉ ra các điểm vi phạm nguyên lý SOLID (đặc biệt là OCP và SRP) khi hệ thống cần thêm phương thức thanh toán mới, voucher mới hoặc đổi phương thức gửi thông báo từ Email sang SMS. Đề xuất một mô hình thiết kế tối ưu."
- **Prompt 2 (Yêu cầu viết code dựa trên kiến trúc đề xuất):**
  > "Từ đề xuất cấu trúc sử dụng Strategy và Factory Pattern ở trên, hãy sinh mã nguồn Java cho các interface và class cụ thể bao gồm: `User`, `Cart`, `Item`, `Order`, `VoucherDiscountStrategy` (cho VIP, FREESHIP), `PaymentStrategy` (cho MOMO, VNPAY), `NotificationService` (cho Email) và class `OrderService` hoàn chỉnh nhận các dependency qua constructor."
- **Prompt 3 (Yêu cầu tối ưu và sửa các điểm thiếu sót):**
  > "Hãy xem xét lại code sinh ra ở lần đầu tiên. Chú ý các trường hợp đặc biệt (edge cases): nếu tổng giá trị giỏ hàng nhỏ hơn giá trị giảm của FREESHIP (30k) thì tiền thanh toán có bị âm không? Nếu mã voucher bị null hoặc không khớp với mã nào thì hệ thống xử lý ra sao? Hãy sửa lại code để đảm bảo tính an toàn hệ thống."
- **Prompt 4 (Hoàn thiện và kiểm thử):**
  > "Hãy sinh một lớp `Main` chứa phương thức `main` giả lập các test case: thanh toán Momo thành công kèm voucher VIP, thanh toán VNPay thành công kèm voucher FREESHIP nhưng sử dụng phương thức thông báo qua SMS thay vì Email, và trường hợp User bị khóa để kiểm chứng khả năng mở rộng của hệ thống."

### 3. Phân tích lỗi AI
- **Lỗi/Điểm chưa tối ưu ở lần sinh code đầu tiên:**
  1. **Lỗi logic tính toán tiền âm**: Lớp `FreeshipDiscountStrategy` ban đầu được sinh ra với dòng lệnh: `return total - 30000;`. Điều này sẽ dẫn đến lỗi logic nghiêm trọng khi tổng hóa đơn dưới 30,000 VND, khiến giá trị đơn hàng bị âm và khách hàng được hoàn tiền ngược khi checkout.
  2. **Lỗi NullPointerException**: AI bỏ qua việc kiểm tra giá trị null cho tham số `paymentMethod` và `voucherCode` trước khi xử lý chuỗi (ví dụ: dùng trực tiếp `.equals()` hoặc `.startsWith()`).
- **Giải pháp khắc phục:**
  1. Sử dụng `Math.max(0, total - 30000)` để chặn dưới giá trị thanh toán luôn lớn hơn hoặc bằng 0.
  2. Thiết kế lớp `NoDiscountStrategy` làm cơ chế fallback mặc định trong `VoucherDiscountFactory` khi voucherCode truyền vào là null hoặc không khớp, ngăn chặn crash hệ thống.
  3. Bổ sung các bước kiểm tra null và chuẩn hóa chuỗi `.toUpperCase()` trong các lớp Factory.

---

## PHẦN 2: BẢO MẬT & SỬA LỖI (JwtAuthenticationFilter)

### 1. Mục tiêu kỹ thuật
- **Nguyên nhân gốc rễ (Root Cause) lỗi 500**: Các Filter chạy ngoài vòng đời của `DispatcherServlet` nên `@RestControllerAdvice` và `@ExceptionHandler` thông thường không thể bắt được ngoại lệ xảy ra trong Filter. Khi `ExpiredJwtException` được ném ra, nó thoát khỏi Filter Chain và đi thẳng lên Servlet Container (Tomcat), khiến server trả về lỗi mặc định 500 Internal Server Error.
- **Giải pháp xử lý tập trung ở tầng cao nhất (Highest Level)**:
  - **Sử dụng `HandlerExceptionResolver`**: Inject instance của `HandlerExceptionResolver` vào [JwtAuthenticationFilter](file:///d:/RE609_NguyenTuanNhut_Hackathon_AI_DE_001/src/security/JwtAuthenticationFilter.java). Khi bắt được bất kỳ ngoại lệ JWT nào, chuyển tiếp nó tới resolver thông qua `resolver.resolveException(...)`. Điều này đẩy ngược ngoại lệ về lại luồng xử lý chuẩn của Spring MVC, cho phép xử lý tập trung tại [GlobalExceptionHandler](file:///d:/RE609_NguyenTuanNhut_Hackathon_AI_DE_001/src/security/GlobalExceptionHandler.java) bằng `@RestControllerAdvice`.
  - **Fallback/Giải pháp thay thế**: Tạo một Custom [JwtAuthenticationEntryPoint](file:///d:/RE609_NguyenTuanNhut_Hackathon_AI_DE_001/src/security/JwtAuthenticationEntryPoint.java) kế thừa `AuthenticationEntryPoint` để Spring Security bắt các lỗi xác thực và định dạng response JSON chuẩn hóa nếu không sử dụng cách resolver.

### 2. Lịch sử Prompt (Prompt Chain)
- **Prompt 1 (Cung cấp mã nguồn lỗi và Log Stacktrace để tìm Root Cause):**
  > "Lớp `JwtAuthenticationFilter` của tôi đang bị crash và trả về lỗi HTTP 500 khi token hết hạn với log lỗi: `io.jsonwebtoken.ExpiredJwtException: JWT expired...`. Tại sao Spring MVC `@ControllerAdvice` thông thường của tôi không bắt được lỗi này? Hãy giải thích cơ chế luồng đi của request qua Filter và DispatcherServlet."
- **Prompt 2 (Yêu cầu sửa lỗi 500 và bảo mật Exception Handling):**
  > "Hãy đề xuất giải pháp xử lý ngoại lệ tập trung ở tầng cao nhất của ứng dụng Spring Boot mà không cần hardcode việc viết JSON thủ công bằng `response.getWriter().write(...)` trong lớp Filter. Hãy sử dụng `HandlerExceptionResolver` để định tuyến ngoại lệ từ Filter về lại `@RestControllerAdvice`."
- **Prompt 3 (Tối ưu hóa Filter Chain & Security Context):**
  > "Trong trường hợp token hết hạn, khi ta gọi `resolver.resolveException`, ta có cần kết thúc chuỗi Filter Chain bằng lệnh `return;` không? Nếu không `return` thì chuyện gì sẽ xảy ra? Hãy viết code hoàn chỉnh lớp `JwtAuthenticationFilter` và `GlobalExceptionHandler` với định dạng JSON đồng nhất dạng `{"error": "AUTH_FAILED", "message": "..."}`."

### 3. Phân tích lỗi AI
- **Lỗi/Điểm chưa tối ưu ở lần sinh code đầu tiên:**
  - AI đề xuất viết một khối `try-catch` đơn giản trực tiếp trong Filter và dùng `response.getWriter().write("{ \"error\": \"AUTH_FAILED\", \"message\": \"" + e.getMessage() + "\" }")` để tự ghi JSON phản hồi.
- **Tại sao không nên chỉ dùng try-catch và ghi trực tiếp trong Filter:**
  1. **Vi phạm Single Responsibility Principle (SRP) & Gắn kết chặt (Tight Coupling)**: Lớp Filter chỉ nên chịu trách nhiệm lọc và xác thực request, không nên ôm đồm cả việc định dạng, cấu hình kiểu dữ liệu (`contentType`), và serialize đối tượng Java sang JSON.
  2. **Không tập trung**: Nếu hệ thống có nhiều bộ lọc (ví dụ: CorsFilter, CustomFilter, RateLimitFilter) hoặc nhiều loại lỗi khác nhau, ta sẽ phải copy-paste khối try-catch và đoạn code serialize này ở khắp mọi nơi. Khi cần thay đổi cấu trúc JSON phản hồi, lập trình viên sẽ phải tìm và sửa đổi ở rất nhiều file khác nhau, dễ dẫn đến thiếu sót.
  3. **Khắc phục**: Sử dụng `HandlerExceptionResolver` chuyển tiếp về `@RestControllerAdvice` giúp tách biệt hoàn toàn logic xác thực (trong Filter) và logic định dạng phản hồi lỗi (trong ControllerAdvice).

---

## PHẦN 3: ĐỀ XUẤT THIẾT KẾ HỆ THỐNG & SƠ ĐỒ ERD

### 1. Đề xuất & Phản biện Tech Stack
- **Prompt yêu cầu AI đề xuất Tech Stack:**
  > "Tôi đang xây dựng dự án 'Rikkei Logistics' phục vụ giao hàng siêu tốc với các nghiệp vụ: 3 vai trò người dùng (Khách hàng, Tài xế, Admin), tính phí giao hàng phức tạp (khoảng cách, khối lượng, VIP, Voucher), và theo dõi vị trí tài xế theo thời gian thực (Real-time). Hãy đề xuất một Tech Stack tối ưu và giải thích chi tiết lý do lựa chọn."
- **Tóm tắt giải pháp công nghệ đề xuất:**
  - **Frontend Mobile (Khách hàng / Tài xế):** **Flutter** (Tiết kiệm chi phí, dùng chung 90% codebase cho cả ứng dụng Khách hàng và Tài xế, hiệu năng render bản đồ mượt mà).
  - **Frontend Web (Admin):** **Next.js** + Tailwind CSS (Xây dựng dashboard nhanh chóng, hỗ trợ server-side rendering tốt cho các tác vụ thống kê và quản trị).
  - **Backend (Core APIs):** **Spring Boot** (Java) (Quản lý luồng giao dịch an toàn, dễ áp dụng các thiết kế Design Pattern cho rule engine tính phí giao hàng phức tạp).
  - **Cơ sở dữ liệu chính:** **PostgreSQL** kết hợp **PostGIS** extension (Hỗ trợ tuyệt vời cho việc lưu trữ và truy vấn tọa độ địa lý, tìm kiếm tài xế gần nhất bằng R-Tree index).
  - **Truyền nhận dữ liệu Real-time:** **WebSockets** và **Redis Pub/Sub** (Nhận luồng tọa độ GPS liên tục từ app tài xế và broadcast về app khách hàng).
  - **Message Broker:** **Apache Kafka** (Xử lý các event đặt đơn, ghép cặp tài xế và gửi thông báo bất đồng bộ).
- **Nhận xét & Phản biện giải pháp:**
  - *Đồng ý*: Việc chọn **PostgreSQL + PostGIS** là cực kỳ chuẩn xác và bắt buộc cho hệ thống Logistics. Nếu sử dụng MySQL thông thường hoặc MongoDB, việc tính toán khoảng cách giữa các tọa độ GPS thực tế trên bản đồ sẽ rất chậm và thiếu chính xác.
  - *Phản biện 1 (Mở rộng WebSockets)*: AI đề xuất giải pháp WebSockets cơ bản chạy trực tiếp trên một instance Spring Boot duy nhất. Điều này không khả thi ở môi trường production thực tế do số lượng kết nối duy trì đồng thời từ hàng vạn thiết bị di động sẽ gây cạn kiệt tài nguyên (socket descriptor).
    - *Giải pháp khắc phục*: Phải tích hợp thêm **Redis Pub/Sub** hoặc sử dụng **AWS IoT Core** ở phía trước làm cầu nối tin nhắn. Khi hệ thống Backend scale-out (nhiều instance), Redis Pub/Sub sẽ đồng bộ tọa độ GPS giữa các instance khác nhau để truyền đúng về client.
  - *Phản biện 2 (Lưu trữ Log tọa độ)*: AI đề xuất lưu lịch sử tọa độ di chuyển trực tiếp vào bảng `ORDERS` dưới dạng JSON. Việc này sẽ khiến bảng đơn hàng phình to cực nhanh, làm chậm toàn bộ các truy vấn lọc đơn hàng của Admin.
    - *Giải pháp khắc phục*: Tách lịch sử di chuyển ra một bảng riêng là `ORDER_STATUS_HISTORY` (hoặc sử dụng database chuyên dụng cho Time-series như InfluxDB / TimescaleDB để tối ưu lưu trữ log GPS).

### 2. Kỹ năng phân tích thực tế (Entity Analysis)
- **Prompt yêu cầu AI phân tích thực thể:**
  > "Hãy bóc tách các thực thể (Entities) cốt lõi và các thuộc tính quan trọng cho cơ sở dữ liệu của dự án 'Rikkei Logistics'. Nêu rõ các mối quan hệ giữa chúng và đề xuất giải pháp xử lý bài toán Concurrency (nhiều tài xế cùng tranh chấp nhận một đơn hàng giao hàng siêu tốc)."
- **Danh sách các thực thể cốt lõi:**
  1. **USERS**: Tài khoản người dùng chung (`id` PK, `username`, `password_hash`, `email`, `phone_number`, `role` [CUSTOMER/DRIVER/ADMIN], `status` [ACTIVE/LOCKED], `created_at`).
  2. **CUSTOMER_PROFILES**: Thông tin khách hàng (`id` PK, `user_id` FK, `tier` [REGULAR/VIP]).
  3. **DRIVER_PROFILES**: Thông tin tài xế (`id` PK, `user_id` FK, `vehicle_number`, `vehicle_type`, `is_active`, `current_lat`, `current_lng`).
  4. **VOUCHERS**: Mã giảm giá (`code` PK, `discount_value` [Max 50k], `max_weight_limit` [Chặn nếu weight > 30kg], `expiry_date`).
  5. **ORDERS**: Đơn hàng (`id` PK, `customer_id` FK, `driver_id` FK, `pickup_address`, `pickup_lat`/`pickup_lng`, `delivery_address`, `delivery_lat`/`delivery_lng`, `distance`, `weight`, `base_fee`, `weight_surcharge`, `discount_amount`, `total_fee`, `voucher_code` FK, `status`, `created_at`).
  6. **ORDER_STATUS_HISTORY**: Lưu vết vị trí và trạng thái đơn hàng (`id` PK, `order_id` FK, `status`, `latitude`, `longitude`, `changed_at`).
- **Giải pháp xử lý các bài toán thực tế:**
  - **Bài toán Tranh chấp nhận đơn (Concurrency Control)**: Nhiều tài xế cùng lúc nhấn nút nhận một đơn hàng.
    - *Giải pháp*: Áp dụng **Optimistic Locking** (Khóa lạc quan) trên database bằng cách thêm cột `version` vào bảng `ORDERS`. Khi cập nhật gán tài xế vào đơn hàng, câu lệnh SQL sẽ là: `UPDATE orders SET driver_id = ?, version = version + 1 WHERE id = ? AND version = ?`. Tài xế nào thao tác sau sẽ nhận về số dòng cập nhật bằng 0, giao dịch tự động thất bại và hệ thống thông báo "Đơn hàng đã được nhận".
  - **Ràng buộc mã giảm giá & Khối lượng hàng cồng kềnh**:
    - Trước khi áp dụng Voucher, tầng nghiệp vụ (Service) kiểm tra `weight` của đơn hàng từ bảng `ORDERS`. Nếu `weight > 30kg` (hàng cồng kềnh), hệ thống sẽ ném ra ngoại lệ và chặn không cho phép áp dụng voucher.

### 3. Thiết kế sơ đồ ERD
- **Prompt yêu cầu AI thiết kế ERD:**
  > "Dựa trên các thực thể và mối quan hệ đã phân tích ở trên, hãy viết mã Mermaid để vẽ sơ đồ ERD chi tiết mô tả cấu trúc cơ sở dữ liệu cho hệ thống Rikkei Logistics."
- **Mã Mermaid dùng để render sơ đồ:**
  ```mermaid
  erDiagram
      USERS ||--o| CUSTOMER_PROFILES : "has"
      USERS ||--o| DRIVER_PROFILES : "has"
      CUSTOMER_PROFILES ||--o{ ORDERS : "places"
      DRIVER_PROFILES ||--o{ ORDERS : "delivers"
      ORDERS ||--o{ ORDER_STATUS_HISTORY : "tracks"
      VOUCHERS ||--o{ ORDERS : "applied to"

      USERS {
          Long id PK
          String username
          String password_hash
          String email
          String phone_number
          String role "CUSTOMER, DRIVER, ADMIN"
          int status "1=ACTIVE, 0=LOCKED"
          Timestamp created_at
      }

      CUSTOMER_PROFILES {
          Long id PK
          Long user_id FK
          String tier "REGULAR, VIP"
      }

      DRIVER_PROFILES {
          Long id PK
          Long user_id FK
          String vehicle_number
          String vehicle_type
          Boolean is_active
          Double current_latitude
          Double current_longitude
      }

      ORDERS {
          Long id PK
          Long customer_id FK
          Long driver_id FK
          String pickup_address
          Double pickup_latitude
          Double pickup_longitude
          String delivery_address
          Double delivery_latitude
          Double delivery_longitude
          Double distance "km"
          Double weight "kg"
          Double base_fee
          Double weight_surcharge
          Double discount_amount
          Double total_fee
          String voucher_code FK
          String status "DRAFT, ASSIGNING, DELIVERING, COMPLETED, CANCELLED"
          Timestamp created_at
      }

      VOUCHERS {
          String code PK "e.g. FREESHIP50"
          Double discount_value "max 50000"
          Double max_weight_limit "30kg"
          Timestamp expiry_date
      }

      ORDER_STATUS_HISTORY {
          Long id PK
          Long order_id FK
          String status
          Double latitude
          Double longitude
          Timestamp changed_at
      }
  ```
- **Sơ đồ ERD đã được vẽ và lưu tại:** [erd_diagram.png](file:///d:/RE609_NguyenTuanNhut_Hackathon_AI_DE_001/docs/erd_diagram.png)

---
