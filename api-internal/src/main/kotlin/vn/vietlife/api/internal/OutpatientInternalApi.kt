package vn.vietlife.api.internal

import org.springframework.http.ResponseEntity
import vn.vietlife.utils.feign.dto.response.feign.RegisterServiceFeignResponse
import vn.vietlife.utils.payload.FeignResponse
import java.util.*

/**
 * Cổng nội bộ module outpatient — thay thế OutpatientClient (Feign) cho các lời gọi
 * trong cùng process his-core. Chữ ký giữ nguyên 1:1 với Feign client để module payment
 * chỉ cần đổi type khi inject, không đổi logic.
 *
 * Lợi ích cốt lõi: lời gọi tham gia cùng transaction với bên gọi — chuỗi
 * "thu phí → PAID → PENDING_EXECUTION" trở thành nguyên tử.
 */
interface OutpatientInternalApi {

    fun findRegisterServiceById(id: UUID?): FeignResponse<RegisterServiceFeignResponse>

    fun updateLstRegisterService(lstRequestDTO: List<RegisterServiceFeignResponse>): ResponseEntity<Void>

    fun updateStatusRegisterServiceWhenCancelPayment(lstIdRegisterService: List<UUID?>): ResponseEntity<Void>

    fun updatePatientInsurance(patientId: UUID?, registerId: UUID?): FeignResponse<Void>
}
