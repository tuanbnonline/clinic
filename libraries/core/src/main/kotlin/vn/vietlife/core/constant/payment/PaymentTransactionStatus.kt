package vn.vietlife.core.constant.payment

enum class PaymentTransactionStatus {

    INIT,               // Tạo transaction nhưng chưa gọi cổng thanh toán

    // Đang xử lý
    PENDING,            // Đã gửi sang payment gateway, chờ kết quả

    // Thành công
    SUCCESS,            // Thanh toán thành công

    // Thất bại
    FAILED,             // Thanh toán thất bại (sai OTP, không đủ tiền, v.v.)

    // Hủy
    CANCELED,           // User chủ động hủy

    // Quá hạn
    EXPIRED,            // QR / session hết hạn

    // Bất thường
    ERROR,              // Lỗi hệ thống / gateway không xác định

    // Hoàn tiền
    REFUNDING,          // Đang hoàn tiền
    REFUNDED            // Đã hoàn tiền
}
