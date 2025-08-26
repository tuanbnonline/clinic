package vn.vietlife.shared

//Các kiểu dữ liệu kết quả xét nghiệm
enum class TypeData(val displayName: String) {
    NUMBER("Số"), //Định lượng
    TEXT("Ký tự"),//Định tính
    YES_NO("Có/Không"),
    N("Âm tính/Dương tính"),
//    ABNORMAL_FLAG("Bất thường")

//    QUANTITATIVE("Định lượng"), //Định lượng
//    QUALITATIVE("Âm tính/Dương tính"),//Định tính
//    PRESENCE_FLAG("Có mặt/Không có mặt"),
//    SEMI_QUANTITATIVE("Bán định tính"),
//    ABNORMAL_FLAG("Bất thường")
}

//Cờ Bất thường
enum class AbnormalFlag {
    H, //HIGH
    L, //LOW
    N //NORMAL
}

//Định tính (Positive/Negative)
enum class QualitativeResultType {
    POSITIVE, //Dương tính
    NEGATIVE //  Âm tính
}


enum class PresenceResultType {
    PRESENT, //Có mặt
    ABSENT // Không có mặt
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
