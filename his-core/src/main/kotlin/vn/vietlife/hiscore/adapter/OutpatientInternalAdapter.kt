package vn.vietlife.hiscore.adapter

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Component
import vn.vietlife.api.internal.OutpatientInternalApi
import vn.vietlife.outpatientservice.business.register.controller.PatientInsuranceController
import vn.vietlife.outpatientservice.business.register.controller.RegisterServiceController
import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity
import vn.vietlife.utils.feign.dto.response.feign.RegisterServiceFeignResponse
import vn.vietlife.utils.payload.FeignResponse
import java.util.*

/**
 * Adapter local thay OutpatientClient (Feign): gọi thẳng controller bean của module
 * outpatient trong cùng process. DTO chuyển đổi qua ObjectMapper — giữ đúng ngữ nghĩa
 * serialize/deserialize như đường HTTP cũ, nhưng tham gia cùng transaction với bên gọi.
 */
@Component
class OutpatientInternalAdapter(
    private val registerServiceController: RegisterServiceController,
    private val patientInsuranceController: PatientInsuranceController,
    private val objectMapper: ObjectMapper,
) : OutpatientInternalApi {

    override fun findRegisterServiceById(id: UUID?): FeignResponse<RegisterServiceFeignResponse> {
        val response = registerServiceController.findRegisterServiceById(id!!)
        val dto = response.data?.let { objectMapper.convertValue(it, RegisterServiceFeignResponse::class.java) }
        return FeignResponse(status = response.status, code = response.code, message = response.message, data = dto)
    }

    override fun updateLstRegisterService(lstRequestDTO: List<RegisterServiceFeignResponse>): ResponseEntity<Void> {
        val entities = lstRequestDTO.map { objectMapper.convertValue(it, RegisterServiceEntity::class.java) }
        registerServiceController.updateLstRegisterService(entities)
        return ResponseEntity.ok().build()
    }

    override fun updateStatusRegisterServiceWhenCancelPayment(lstIdRegisterService: List<UUID?>): ResponseEntity<Void> {
        registerServiceController.updateStatusRegisterServiceWhenCancelPayment(lstIdRegisterService)
        return ResponseEntity.ok().build()
    }

    override fun updatePatientInsurance(patientId: UUID?, registerId: UUID?): FeignResponse<Void> {
        patientInsuranceController.updatePatientInsurance(patientId, registerId)
        return FeignResponse()
    }
}
