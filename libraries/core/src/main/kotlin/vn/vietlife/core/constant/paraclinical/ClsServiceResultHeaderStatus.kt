package vn.vietlife.core.constant.paraclinical

enum class ClsServiceResultHeaderStatus {
    /** Khi người dùng Click vào nhận mẫu (dùng cho các xét nghiệm) */
    RECEIVED,

    /** Khi người dùng click vào Thực hiện */
    PROCESSING,

    /** Khi người dùng Click vào gửi mẫu (Với xét nghiệm đơn vị ngoài) */
    TAKE_OUT,

    /** Khi người dùng xác nhận: nhận mẫu đơn vị ngoài về */
    TAKE_IN,

    /** Khi người dùng lưu tạm */
    DRAFT,

    /** Khi người dùng lưu lại */
    PENDING_CONFIRMATION,

     /** Khi người dùng Lưu kết quả hoặc xác nhận */ //không dùng
    CONFIRMED,

    /** Khi người dùng Lưu kết quả hoặc xác nhận */
    PENDING_RESULT,

    /** Khi người dùng trả kết quả */
    COMPLETE,

    /** Khi người dùng Click hủy thực hiện */
    CANCEL,

    PENDING_EXECUTION
}