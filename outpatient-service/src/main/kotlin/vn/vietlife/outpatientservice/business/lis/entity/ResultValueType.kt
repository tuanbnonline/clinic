package vn.vietlife.outpatientservice.business.lis.entity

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
    HIGH, //HIGH
    LOW, //LOW
    NORMAL //NORMAL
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
enum class SemiQuantitativeResultType {
    NONE,      // (Có thể dùng khi không áp dụng bán định lượng)
    PLUS_1,    // +
    PLUS_2,    // ++
    PLUS_3,    // +++
    PLUS_4,    // ++++
    PLUS_5     // +++++
}
