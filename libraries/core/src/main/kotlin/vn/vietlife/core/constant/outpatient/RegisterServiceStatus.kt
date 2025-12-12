package vn.vietlife.core.constant.outpatient

enum class RegisterServiceStatus {
    //Tạo mơi
    CREATED,

    //Chờ thanh toán
    PENDING_PAYMENT,

    //Chờ thực hiện
    PENDING_EXECUTION,

    //Đang thực hiện
    EXECUTING,

    //Chờ xác nhận
    PENDING_CONFIRMATION,

    //Chờ kết quả
    PENDING_RESULT,

    //Đã trả kết quả
    RELEASE_RESULTS,

    //Đã hủy
    CANCELED,

    //Đã thực hiện
    EXECUTED,
}