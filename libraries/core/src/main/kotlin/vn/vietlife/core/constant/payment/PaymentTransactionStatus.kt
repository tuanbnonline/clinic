package vn.vietlife.core.constant.payment

enum class PaymentTransactionStatus {

    CREATED,               // Tạo transaction nhưng chưa gọi cổng thanh toán

    // Đang xử lý
    //Trạng thái lâu nhất
    PENDING,            // Đã gửi sang payment gateway, chờ kết quả

    // Thành công
    //FINAL
    // đã nhận webhook
    SUCCESS,            // Thanh toán thành công

    // Thất bại
    //FINAL
    //Lỗi từ gateway
    FAILED,             // Thanh toán thất bại (sai OTP, không đủ tiền, v.v.)

    // Hủy
    //FINAL
    CANCELED,           // User chủ động hủy hoặc hệ thống hủy

    // Quá hạn
    EXPIRED,            // QR / session hết hạn

    // Bất thường
    ERROR,              // Lỗi hệ thống / gateway không xác định

    // Hoàn tiền
    REFUNDING,          // Đang hoàn tiền
    REFUNDED            // Đã hoàn tiền
}
