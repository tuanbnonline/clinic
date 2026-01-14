package vn.vietlife.core.constant.paraclinical

enum class ClsServiceResultHeaderStatus(val value: String) {
    /** Khi người dùng Click vào nhận mẫu (dùng cho các xét nghiệm) */
    RECEIVED("Đã nhận mẫu"),

    /** Khi người dùng click vào Thực hiện */
    PROCESSING("Đang thực hiện"),

    /** Khi người dùng Click vào gửi mẫu (Với xét nghiệm đơn vị ngoài) */
    TAKE_OUT("Đã gửi mẫu đi"),

    /** Khi người dùng xác nhận: nhận mẫu đơn vị ngoài về */
    TAKE_IN("Đã nhận mẫu về"),

    /** Khi người dùng lưu tạm */
    DRAFT("Kết quả tạm"),

    /** Khi người dùng lưu lại */
    PENDING_CONFIRMATION("Chờ xác nhận"),

    /** Khi người dùng Lưu kết quả hoặc xác nhận */
    CONFIRMED("Kết quả đã xác nhận"),

    /** Khi người dùng Lưu kết quả hoặc xác nhận */
    PENDING_RESULT("Chờ trả kết quả"),

    /** Khi người dùng trả kết quả */
    COMPLETE("Đã trả kết quả"),

    /** Khi người dùng Click hủy thực hiện */
    CANCEL("Hủy trả kết quả"),

    PENDING_EXECUTION("Chờ thực hiện")
}