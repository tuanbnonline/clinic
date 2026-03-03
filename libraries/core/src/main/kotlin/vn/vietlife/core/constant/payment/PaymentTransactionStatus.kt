package vn.vietlife.core.constant.payment

enum class PaymentTransactionStatus {
    PENDING,
    SUCCESS,
    FAILED,
    CANCELLED,

    //Thanh toán 1 phần
    PARTIAL
}
