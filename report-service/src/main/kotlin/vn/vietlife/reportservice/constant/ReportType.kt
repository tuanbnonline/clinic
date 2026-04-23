package vn.vietlife.reportservice.constant

enum class ReportType(val displayName: String) {

    EXAM_PRESCRIPTION("Đơn thuốc"),
    EXAM_PRESCRIPTION_SUMMARY("Đơn thuốc tổng hợp"),
    SPECIALIST_EXAMINATION_RESULT("Kết quả khám chuyên khoa"),
    EXAMINATION_RESULT("Kết quả khám"),
    REGISTER_ORDERS("Phiếu chỉ định dịch vụ"),
    REGISTER_ORDERS_PRICE("Phiếu chỉ định dịch vụ có giá"),
    EXAM_PRESCRIPTION_MANUAL("Đơn thuốc kê ngoài"),
    REGISTER_ORDERS_SUMMARY("Phiếu chỉ định dịch vụ tổng hợp"),
    REGISTER_ORDER_FOLLOW_UP_APPOINTMENT("Phiếu hẹn tái khám"),
    REFERRAL_HOSPITALIZATION("Giấy giới thiệu vào viện"),
    FEE_STATEMENT("Bảng kê chi phí khám bệnh"),
    REGISTER("Phiếu thông tin tiếp nhận"),
    STOCK_PRES("Phiếu xuất thuốc"),
    STOCK_PRES_FEE("Hoá đơn thu tiền thuốc"),
    MEDICAL_DOCUMENT("Bệnh án ngoại trú"),
}

enum class FormatType(name: String) {
    PDF("PDF"),
    WORD("WORD"),
    EXCEL("EXCEL"),
}