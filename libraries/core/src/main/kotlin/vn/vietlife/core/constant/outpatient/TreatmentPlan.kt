package vn.vietlife.core.constant.outpatient

enum class TreatmentPlan(private val label: String) {
    DISCHARGED_PRESCRIPTION("Ra về - kê đơn"),
    DISCHARGED_NO_PRESCRIPTION("Ra về - không kê đơn"),
    TRANSFER_SITE("Chuyển cơ sở"),
    REFERRAL_HOSPITALIZATION("Giới thiệu nhập viện"),
    TRANSFER_HOSPITAL("Chuyển viện"),
    HOSPITAL_ADMISSION("Nhập viện"),
    OUTPATIENT("Điều trị ngoại trú");

    companion object {
        fun getLabel(name: String) = entries.find { it.name == name }?.label
    }
}