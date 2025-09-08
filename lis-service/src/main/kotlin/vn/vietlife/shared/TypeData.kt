package vn.vietlife.shared

import vn.vietlife.business.lis.test_result.Gender
import vn.vietlife.business.lis.test_result.Gender.FEMALE
import vn.vietlife.business.lis.test_result.Gender.INTERSEX
import vn.vietlife.business.lis.test_result.Gender.MALE
import vn.vietlife.business.lis.test_result.Gender.OTHER
import vn.vietlife.business.lis.test_result.Gender.UNKNOWN

//Các kiểu dữ liệu kết quả xét nghiệm
enum class TypeData(val displayName: String) {
    NUMERIC("Số"), //Định lượng
    TEXT("Ký tự"),//Định tính

//    YES_NO("Có/Không"),
//    N("Âm tính/Dương tính"),
//    ABNORMAL_FLAG("Bất thường")

//    QUANTITATIVE("Định lượng"), //Định lượng
//    QUALITATIVE("Âm tính/Dương tính"),//Định tính
//    PRESENCE_FLAG("Có mặt/Không có mặt"),
//    SEMI_QUANTITATIVE("Bán định tính"),
//    ABNORMAL_FLAG("Bất thường")
}

//Cờ Bất thường
enum class AbnormalFlag {
    HIGH, //HIGH
    LOW, //LOW
    NORMAL //NORMAL
}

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
