package vn.vietlife.utils

object StatusLabelUtils {

    private val REGISTER_SERVICE_STATUS_MAP = mapOf(
        "EXECUTING" to "Đang thực hiện",
        "PENDING_CONFIRMATION" to "Chờ xác nhận",
        "PENDING_RESULT" to "Chờ trả kết quả",
        "RELEASE_RESULTS" to "Đã trả kết quả",
        "CANCELED" to "Đã hủy",
        "CREATED" to "Tạo mới",
        "EXECUTED" to "Đã thực hiện",
        "PENDING_EXECUTION" to "Chờ thực hiện",
        "PENDING_PAYMENT" to "Chờ thanh toán"
    )

    private val EXAMINATION_STATUSES = mapOf(
        "NEW" to "Tạo mới",
        "IN_PROGRESS" to "Đang thực hiện",
        "IN_PROGRESS_PARACLINICAL" to "Đang thực hiện CLS",
        "COMPLETED" to "Hoàn thành",
        "CANCELED" to "Bị hủy"
    )

    private val FEE_STATUSES = mapOf(
        "UNPAID" to "Chưa thanh toán",
        "PAID" to "Đã thanh toán"
    )

    private val EXAM_NURSING_STATUSES = mapOf(
        "NOT_CARED" to "Chưa chăm sóc",
        "IN_PROGRESS" to  "Đang chăm sóc",
        "COMPLETED" to "Hoàn thành",
    )

    private val CLS_SERVICE_RESULT_STATUS_MAP = mapOf(
        "RECEIVED" to "Đã nhận mẫu",
        "PROCESSING" to "Đang thực hiện",
        "TAKE_OUT" to "Gửi mẫu ra ngoài",
        "TAKE_IN" to "Nhận mẫu từ ngoài",
        "DRAFT" to "Lưu tạm",
        "PENDING_CONFIRMATION" to "Chờ xác nhận",
        "CONFIRMED" to "Đã xác nhận",
        "PENDING_RESULT" to "Chờ kết quả",
        "COMPLETE" to "Hoàn thành",
        "CANCEL" to "Đã hủy",
        "PENDING_EXECUTION" to "Chờ thực hiện"
    )

    private val INVOICE_STATUS_MAP = mapOf(
        "DRAFT" to "Nháp",
        "ISSUED" to "Ban hành",
        "CANCELLED" to "Hủy",
        "ADJUSTED" to "Đã điều chỉnh",
        "REPLACED" to "Đã thay thế",
        "DELETED" to "Đã xóa"
    )

    fun getRegisterServiceStatusLabel(status: String?): String {
        return REGISTER_SERVICE_STATUS_MAP[status] ?: ""
    }

    fun getExaminationStatusLabel(status: String?): String {
        return EXAMINATION_STATUSES[status] ?: ""
    }

    fun getFeeStatusLabel(status: String?): String {
        return FEE_STATUSES[status] ?: ""
    }

    fun getExamNursingStatus(status: String?): String {
        return EXAM_NURSING_STATUSES[status] ?: ""
    }

    fun getClsServiceResultStatusLabel(status: String?): String {
        return CLS_SERVICE_RESULT_STATUS_MAP[status] ?: ""
    }

    fun getInvoiceStatusLabel(status: String?): String {
        return INVOICE_STATUS_MAP[status] ?: ""
    }
}
