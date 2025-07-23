package vn.vietlife.outpatientservice.business.register.entity.cls

//Các kiểu dữ liệu kết quả xét nghiệm
enum class ResultValueType {
    QUANTITATIVE, //Định lượng
    QUALITATIVE,//Định tính
    PRESENCE_FLAG,
    SEMI_QUANTITATIVE,
    ABNORMAL_FLAG
}

//Cờ Bất thường
enum class AbnormalFlag {
    H, //HIGH
    L, //LOW
    N //NORMAL
}

//Định tính (Positive/Negative)
enum class QualitativeResultType {
    POS, //POSITIVE
    NEG//   NEGATIVE
}

//Có mặt / Không có mặt
enum class PresenceResultType {
    PRESENT,
    ABSENT
}

//Ban Dinh Tinh
enum class SemiQuantitativeResultType{
    NONE,      // (Có thể dùng khi không áp dụng bán định lượng)
    PLUS_1,    // +
    PLUS_2,    // ++
    PLUS_3,    // +++
    PLUS_4,    // ++++
    PLUS_5     // +++++
}
