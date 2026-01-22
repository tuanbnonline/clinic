package vn.vietlife.core.constant.outpatient

enum class ServiceResultTestStatus(val value: String) {
    DRAFT("Tạm"), CONFIRM("Đã xác nhận"), CANCEL("Hủy");

//    companion object {
//        fun toMap(): Map<String, String> {
//            return ClsServiceResultHeaderStatus.entries.associate { it.name to it.value }
//        }
//    }
}
