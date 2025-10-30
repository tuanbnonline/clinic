package vn.vietlife.core.constant.outpatient

enum class RegisterStatus {
    NEW,                           // TẠO MỚI
    IN_EXAMINATION,                // ĐANG KHÁM BỆNH
    WAITING_FOR_LAB,               // CHỜ THỰC HIỆN CẬN LÂM SÀNG
    WAITING_FOR_CONCLUSION,        // CHỜ KẾT LUẬN
    IN_LAB_PROCESS,                // ĐANG THỰC HIỆN CẬN LÂM SÀNG
    COMPLETED,                     // ĐÃ HOÀN TẤT
    FINISHED,                      // ĐÃ KẾT THÚC
    CANCELED                       // BỊ HỦY
}
