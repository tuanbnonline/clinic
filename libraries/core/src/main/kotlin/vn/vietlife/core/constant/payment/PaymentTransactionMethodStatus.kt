package vn.vietlife.core.constant.payment

enum class PaymentTransactionMethodStatus {
    CREATED,// Tạo transaction nhưng chưa làm gì cả

    // Đang xử lý
    //Trạng thái lâu nhất
    PENDING,            // Đã gửi sang payment gateway, chờ kết quả

    SUCCESS,            // Thanh toán thành công

    FAILED,             // Thanh toán thất bại (sai OTP, không đủ tiền, v.v.)

    CANCELED,           // User chủ động hủy hoặc hệ thống hủy
    EXPIRED,     // QR hết hạn
    REFUNDED     // đã hoàn tiền
}