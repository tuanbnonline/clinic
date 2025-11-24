package vn.vietlife.outpatientservice.business.register.dto.response.registerservice

import java.time.LocalDateTime
import java.util.UUID

data class OtherMedicalServiceOrdersListDTO(
    val registerServiceId: UUID? = null,
    val registerCode: String? = null,
    val patientFullName: String? = null,
    val genderName: String? = null,
    val registerTypeName: String? = null,
    val resourceVisitName: String? = null,
    val phoneNumber: String? = null,
    val serviceName: String? = null,
    val registerOrderNumber: String? = null,
    val empUserOrderName: String? = null,
    val registerServiceCreateAt: LocalDateTime? = null,
    val registerServiceStatus: String? = null,
    val registerServiceFeeStatus: String? = null,
    val feeNumber: String? = null,
    val feeId: String? = null,
    val confirmAt: LocalDateTime? = null,
    val userConfirmName: String? = null,
    val registerId: UUID? = null,
    val serviceComboCustomerId: UUID? = null
) {
    fun getRegisterServiceStatusLabel(): String {
        return when (registerServiceStatus) {
            "CREATED" -> "Khởi tạo"
            "PENDING_PAYMENT" -> "Chờ thanh toán"
            "PENDING_EXECUTION" -> "Chờ thực hiện"
            "EXECUTING" -> "Đang thực hiện"
            "EXECUTED" -> "Đã thực hiện"
            "PENDING_CONFIRMATION" -> "Chờ xác nhận"
            "PENDING_RESULT" -> "Chờ kết quả"
            "RELEASE_RESULTS" -> "Trả kết quả"
            "CANCELLED", "CANCELED" -> "Đã hủy"
            else -> ""
        }
    }

    fun getRegisterServiceFeeStatusLabel(): String {
        return when (registerServiceFeeStatus) {
            "UNPAID" -> "Chưa thanh toán"
            "PAID" -> "Đã thanh toán"
            else -> ""
        }
    }
}
