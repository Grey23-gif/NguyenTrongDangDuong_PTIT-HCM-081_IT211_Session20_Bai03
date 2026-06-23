# BT3 - Inventory System

Dự án tập trung vào 2 phần:

- Xác thực Stateless bằng JWT với Access Token và Refresh Token.
- Thống kê lịch sử mua hàng cá nhân hoàn toàn bằng Stream API trên bộ nhớ.

Tài khoản mẫu:

- `warehouse` / `123456`

Điểm kỹ thuật chính:

- Filter luôn kiểm tra token JWT và trạng thái phiên trong DB trước khi cho phép truy cập `/api/inventory/orders/**`.
- API `/api/inventory/orders/my-summary` chỉ tính các đơn `COMPLETED`.
- Tổng tiền dùng `flatMap`, `mapToDouble`, `sum`.
- Danh sách sản phẩm đã mua dùng `flatMap`, `map`, `distinct`.
