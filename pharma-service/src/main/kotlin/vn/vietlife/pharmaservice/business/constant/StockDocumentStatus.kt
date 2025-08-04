package vn.vietlife.pharmaservice.business.constant


enum class StockDocumentStatus {
    //Tạo mới
    DRAFT,

    //Chờ xuất
    WAITING_EXPORT,

    //Đã xuat
    EXPORTED,

    //Chờ nhận
    WAITING_RECEIVE,

    //Đã hoàn tất
    COMPLETED,

}