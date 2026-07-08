package vn.vietlife.outpatientservice.business.register.controller

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.outpatientservice.business.register.dto.request.CustomerRequest
import vn.vietlife.outpatientservice.business.register.dto.request.PatientSearchRequestDTO
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import vn.vietlife.outpatientservice.business.register.service.CustomerService
import vn.vietlife.outpatientservice.business.register.service.PatientService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController("outpatientCustomerController") // P3: tranh trung ten bean giua cac module his-core
@RequestMapping("/api/v1/customers")
class CustomerController(
    val patientService: PatientService,
    val customerService: CustomerService,
    private val objectMapper: ObjectMapper,
) {

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(patientService.findById(id))

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(customerService.getByIdDetail(id))

    @GetMapping("/{id}/general")
    fun getByIdGeneral(@PathVariable id: UUID) = BaseResponse(customerService.findByIdGeneral(id))

    @PostMapping(consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun createCustomer(@ModelAttribute request: CustomerRequest) = BaseResponse(customerService.createCustomer(request))

    @PostMapping("feign", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun createCustomerFeign(
        @RequestPart("request") requestStr: String,
        @RequestPart("avatar") avatar: MultipartFile?,
    ): BaseResponse<PatientEntity> {
        val request = objectMapper.readValue(requestStr, CustomerRequest::class.java)
        return BaseResponse(customerService.createCustomer(request.apply {
            if (administrativeInfo.avatar == null) {
                administrativeInfo.avatar = avatar
            }
        }))
    }

    @GetMapping
    fun searchPatient(search: PatientSearchRequestDTO, pageable: Pageable) =
        BaseResponse(customerService.searchCustom(search, pageable))

    @PutMapping("/{id}")
    fun updateCustomer(@PathVariable id: UUID, @ModelAttribute request: CustomerRequest) =
        BaseResponse(customerService.updateCustomer(id, request))

    @DeleteMapping("/{patientId}")
    fun deletePatient(@PathVariable patientId: UUID) = BaseResponse(customerService.delete(patientId))

    @GetMapping("/export")
    fun export(search: PatientSearchRequestDTO, response: HttpServletResponse)
            = customerService.exportJdbcStreaming(search, response)
}