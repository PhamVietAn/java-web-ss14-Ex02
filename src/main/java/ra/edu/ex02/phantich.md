### Phân tích nghiệp vụ Hủy đơn và Hoàn kho

1. Tại sao đơn hàng vẫn bị đổi trạng thái khi bước Hoàn kho lỗi?
- Khi không khai báo Transaction rõ ràng, Hibernate/JDBC thường hoạt động ở chế độ auto-commit hoặc flush dữ liệu cục bộ.
- Lệnh `session.update(order)` đã được thực thi và có thể đã ghi nhận xuống cơ sở dữ liệu.
- Khi tiến trình chạy đến lệnh lấy Product, nếu `order.getProductId()` trả về null, chương trình sẽ ném ra NullPointerException. Luồng thực thi văng ngay vào khối `catch`, bỏ qua lệnh cộng lại `Stock`, nhưng trạng thái `CANCELLED` của Order trước đó không được thu hồi (rollback).

2. Thiệt hại cho kho hàng (Business Impact):
- Mất đồng bộ dữ liệu: Đơn hàng bị hủy tức là khách không mua nữa, nhưng số lượng sản phẩm không được cộng trả lại vào kho.
- Thất thoát doanh thu ảo: Hệ thống báo hết hàng (do kho ảo bị trừ vĩnh viễn) dù thực tế trong kho vật lý vẫn còn hàng, dẫn đến việc không thể bán sản phẩm đó cho khách hàng khác.