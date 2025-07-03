package vn.vietlife.pharmaservice.business.constant


enum class StockDocumentStatus {
    //Tạo mới
    CREATING,

    //Chờ xuất
    WAITING_EXPORT,

    //Đã xuat
    EXPORTED,
}