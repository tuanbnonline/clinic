package vn.vietlife.core.constant.pharma


enum class StockDocumentStatus {
    //Tạm
    DRAFT,

    //Tạo mới
    CREATED,

    //Chờ xuất
    WAITING_EXPORT,

    //Đã xuat
    EXPORTED,

    //Chờ nhận
    WAITING_RECEIVE,

    //Đã nhập kho
    RECEIVED,

    //Nhận 1 phần
    RECEIVED_PARTIAL,

    //Đã hoàn tất
    COMPLETED,

    //Đã hủy
    CANCELLED,

    //Chờ xác nhận
    WAITING_CONFIRM,

    //Chờ duyệt
    WAITING_APPROVE,

    //Từ chối nhận
    RECEIVE_REJECTED,

    //Từ chối
    REJECTED,
}