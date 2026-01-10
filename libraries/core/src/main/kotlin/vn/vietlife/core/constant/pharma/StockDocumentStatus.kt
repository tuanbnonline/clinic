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

    //Đã hoàn tất
    COMPLETED,

    //Đã hủy
    CANCELLED,

    //Chờ xác nhận
    WAITING_CONFIRM,

    //Từ chối nhận
    RECEIVE_REJECTED,
}