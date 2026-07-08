package vn.vietlife.utils.feign.common

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.outpatient.RegisterOrderStatus
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.utils.feign.config.FeignConfig
import vn.vietlife.utils.feign.config.MultipartFeignConfig
import vn.vietlife.utils.feign.dto.request.CreatePatientDTO
import vn.vietlife.utils.feign.dto.request.outpatient.ExamPrescriptionFeignRequest
import vn.vietlife.utils.feign.dto.request.outpatient.ExamPrescriptionFeignResponse
import vn.vietlife.utils.feign.dto.request.outpatient.RegisterPoliciesRequestDTO
import vn.vietlife.utils.feign.dto.response.*
import vn.vietlife.utils.feign.dto.response.feign.RegisterPolicyFeignResponse
import vn.vietlife.utils.feign.dto.response.feign.RegisterServiceFeignResponse
import vn.vietlife.utils.feign.dto.response.outpatient.ConclusionPrescriptionFeignResponse
import vn.vietlife.utils.feign.dto.response.outpatient.RegisterOrderFeignResponse
import vn.vietlife.utils.feign.dto.response.register.PrescribedServiceFeignResponse
import vn.vietlife.utils.payload.FeignResponse
import java.time.LocalDateTime
import java.util.*

// P2: outpatient-service hợp nhất vào his-core; contextId giữ bean tách biệt
@FeignClient(name = "his-core", contextId = "outpatientClient", configuration = [FeignConfig::class, MultipartFeignConfig::class])
interface OutpatientClient {

    @PostMapping("/api/v1/patients")
    fun createPatient(@RequestBody entity: CreatePatientDTO): FeignResponse<PatientResponseDTO>


    @GetMapping("/api/v1/patients/{id}")
    fun getById(@PathVariable id: UUID): FeignResponse<PatientFeignResponse>

    @PostMapping("api/v1/customers/feign", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    fun createCustomer(
        @RequestPart("request", required = false) request: String?,
        @RequestPart("avatar", required = false) avatar: MultipartFile?,
    ): FeignResponse<PatientFeignResponse>

    @GetMapping("/api/v1/register-service/{id}")
    fun findRegisterServiceById(@PathVariable id: UUID?): FeignResponse<RegisterServiceFeignResponse>

    @PutMapping("/api/v1/register-service/update-list-register-service")
    fun updateLstRegisterService(@RequestBody lstRequestDTO: List<RegisterServiceFeignResponse>): ResponseEntity<Void>

    @GetMapping("/api/v1/service-customer-combos/{id}")
    fun findServiceCustomerComboById(@PathVariable id: UUID?): FeignResponse<ServiceCustomerComboFeignResponse>

    @GetMapping("/api/v1/exam/{id}")
    fun getByExamId(@PathVariable id: UUID?): FeignResponse<ExamResponse>

    @PostMapping("/api/v1/exam/insert-after-payment")
    fun insertExam(@RequestBody lstRegisterServiceId: MutableList<UUID>): ResponseEntity<Void>

    @PutMapping("/api/v1/register-service/update-execute-parachlinical")
    fun updateRegisterServiceWhenExecuteParaclinical(
        @RequestParam registerServiceId: UUID,
        @RequestParam registerServiceStatus: RegisterServiceStatus?,
        @RequestParam userService: UUID?,
        @RequestParam deptService: UUID?,
        @RequestParam("isFilm") isFilm: Boolean,
    ): ResponseEntity<Void>

    @PutMapping("/api/v1/register-service/update-cancel-parachlinical")
    fun updateStatusRegisterServiceWhenCancelParaclinical(
        @RequestParam registerServiceId: UUID,
        @RequestParam registerServiceStatus: RegisterServiceStatus?,
    ): ResponseEntity<Void>

    @PostMapping("/api/v1/register-service/waiting-patient-services")
    fun getWaitingPatientServices(@RequestBody serviceIdMap: Map<String, List<UUID>>,): FeignResponse<List<PatientWaitingServiceFeignResponse>>

    @PostMapping("/api/v1/exam-prescription/by-register-service")
    fun createExamPresByRegisterService(@RequestBody request: ExamPrescriptionFeignRequest): FeignResponse<ExamPrescriptionFeignResponse>

    @PutMapping("/api/v1/register-service/update-cancel-payment")
    fun updateStatusRegisterServiceWhenCancelPayment(
        @RequestParam lstIdRegisterService: List<UUID?>,
    ): ResponseEntity<Void>

    @PutMapping("/api/v1/register-order/status")
    fun updateRegisterOrderStatus(
        @RequestParam registerOrderId: UUID,
        @RequestBody status: RegisterOrderStatus
    ): FeignResponse<Void>

    @PutMapping("/api/v1/register-service/status")
    fun updateRegisterServiceStatus(
        @RequestParam registerServiceId: UUID,
        @RequestBody status: RegisterServiceStatus
    ): FeignResponse<Void>

    @PutMapping("/api/v1/register-service/{id}/change-status")
    fun changeStatusRegisterService(
        @PathVariable id: UUID,
        @RequestParam status: RegisterServiceStatus,
        @RequestParam startTime: LocalDateTime? = null,
        @RequestParam setStartTime: Boolean = false,
    ): FeignResponse<RegisterServiceFeignResponse>

    @GetMapping("/api/v1/register-service/{registerOrderId}/prescribed-service")
    fun getAllPrescribedServiceByRegisterOrderId(@PathVariable registerOrderId: UUID): FeignResponse<List<PrescribedServiceFeignResponse>>

    @PutMapping("/api/v1/register-service/{id}/patch-value")
    fun patchValueRegisterService(
        @PathVariable id: UUID,
        @RequestBody data: Map<String, Any?>,
    ): FeignResponse<Any>

    @PutMapping("/api/v1/patient-insurance/update-paid")
    fun updatePatientInsurance(@RequestParam patientId: UUID?, @RequestParam registerId: UUID?): FeignResponse<Void>

    @PutMapping("/api/v1/register-order/{registerOrderId}/out-service")
    fun updateRegisterOrderSendOut(
        @PathVariable registerOrderId: UUID,
    ): FeignResponse<Void>

    @PostMapping("/api/v1/register-policies/appointment/{appointmentId}")
    fun createRegisterPolicies(
        @RequestBody request: RegisterPoliciesRequestDTO,
        @PathVariable appointmentId: UUID?
    ): ResponseEntity<Void>

    @GetMapping("/api/v1/register-policies/appointment/{appointmentId}")
    fun getAllByAppointmentId(@PathVariable appointmentId: UUID?): FeignResponse<List<RegisterPolicyFeignResponse>>

    @PostMapping("/api/v1/register-order/split")
    fun splitRegisterOrder(registerServiceIds: List<UUID>?): FeignResponse<RegisterOrderFeignResponse>


    @GetMapping("/api/v1/exam-prescription/by-code/details")
    fun getDetailByCode(@RequestParam presCode:String): FeignResponse<ConclusionPrescriptionFeignResponse>
}