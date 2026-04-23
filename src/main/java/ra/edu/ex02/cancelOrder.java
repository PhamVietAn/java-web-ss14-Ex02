package ra.edu.ex02;

import org.hibernate.Session;
import org.hibernate.Transaction;


public void cancelOrder(Long orderId) {
    Session session = HibernateUtils.getSessionFactory().openSession();
    Transaction transaction = null;

    try {
        // Khởi tạo Transaction ở đây
        transaction = session.beginTransaction();

        Order order = session.get(Order.class, orderId);
        if (order == null) {
            throw new Exception("Đơn hàng không tồn tại!");
        }

        // Bước 1: Hủy đơn hàng
        order.setStatus("CANCELLED");
        session.update(order);

        // Bước 2: Hoàn kho (Giả sử đơn hàng có 1 sản phẩm chính)
        Product product = session.get(Product.class, order.getProductId());
        if (product == null) {
            throw new Exception("Không tìm thấy sản phẩm để hoàn kho!");
        }
        product.setStock(product.getStock() + order.getQuantity());
        session.update(product);

        // Xác nhận hoàn tất tất cả các bước trên
        transaction.commit();

    } catch (Exception e) {
        // Xử lý để khôi phục dữ liệu nếu có bất kỳ lỗi nào xảy ra
        if (transaction != null) {
            transaction.rollback();
            System.out.println("Đã rollback: Hoàn tác trạng thái đơn hàng do lỗi hoàn kho.");
        }
        System.out.println("Lỗi: " + e.getMessage());
    } finally {
        session.close();
    }
}