package vn.vietlife.core.constant.paraclinical

enum class DoiTuongXNSoiTrucTiep(val label: String) {
    VI_KHUAN_AI_KHI("VK ái khí"),
    VI_KHUAN_KI_KHI("VK kỵ khí"),
    NAM("Nấm");

    companion object {
        fun parse(label: String): DoiTuongXNSoiTrucTiep {
            val obj = DoiTuongXNSoiTrucTiep.entries.firstOrNull { it.label == label }
            if (obj == null)
                throw IllegalArgumentException("Không xác định được đối tượng xét nghiệm soi trực tiếp: $label")
            return obj
        }
    }

}

enum class DoiTuongXNViSinhVat(val label: String) {
    _1("1"),
    _2("2");

    companion object {
        fun parse(label: String): DoiTuongXNViSinhVat {
            val obj = DoiTuongXNViSinhVat.entries.firstOrNull { it.label == label }
            if (obj == null)
                throw IllegalArgumentException("Không xác định được đối tượng xét nghiệm soi trực tiếp: $label")
            return obj
        }
    }
}

enum class KQKhangSinhDo {
    S, I, R
}


