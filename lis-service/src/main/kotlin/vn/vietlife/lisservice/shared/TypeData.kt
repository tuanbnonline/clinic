package vn.vietlife.lisservice.shared

//Các kiểu dữ liệu kết quả xét nghiệm


//Cờ Bất thường

//Định tính
enum class QualitativeResultType(val displayName: String) {
    POSITIVE("Dương tính"), //Dương tính
    NEGATIVE("Âm tính"), //  Âm tính
    PRESENT("Có mặt"), //Có mặt
    ABSENT("Không có mặt"), // Không có mặt
    UNKNOWN(""); // Không có mặt

    companion object {
        fun parse(value: String?): QualitativeResultType {
            return when (value) {
                "Positive", "POS", "+" -> POSITIVE
                "Negative", "NEG", "-" -> NEGATIVE
                "Present" -> PRESENT
                "Absent" -> ABSENT
                else -> UNKNOWN
            }
        }
    }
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
