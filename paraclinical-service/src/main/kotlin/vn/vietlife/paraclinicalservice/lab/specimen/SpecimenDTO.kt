package vn.vietlife.paraclinicalservice.lab.specimen

import jakarta.validation.constraints.NotNull
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import java.time.LocalDateTime
import java.util.*


interface PrescribedServiceReceptionResponse {
    val sid: String?
    val serviceId: UUID?
    val serviceCode: String?
    val serviceName: String?
    val lis: Boolean?
    val serviceGroupId: UUID?
    val serviceGroupCode: String?
    val registerOrderNumber: String?
    val registerOrderId: String?
    val outService: Boolean?
    val registerServiceId: String?
    val extraRegisterOrderId: UUID?
    val registerServiceStatus: RegisterServiceStatus?
    val separatePrint: Boolean?
}

class SpecimenReceptionRequest {
    var collectedBy: UUID? = null
    var samplingSite: UUID? = null

    @field:NotNull(message = "Mẫu bệnh phẩm không được để trống.")
    var sampleType: UUID? = null
}

class SpecimenReceptionResponse {
    var sid: String? = null
    var pid: String? = null
    var registerCode: String? = null
    var patientName: String? = null
    var gender: String? = null
    var yearOfBirth: Int? = null
    var phoneNumber: String? = null
    var fullAddress: String? = null
    var diagnosis: String? = null
    var serviceGroupCode: String? = null
    var deptBy: String? = null
    var deptName: String? = null

    var orderBy: UUID? = null
    var orderName: String? = null
    var orderAt: LocalDateTime? = null

    var samplingSite: UUID? = null
    var sampleType: UUID? = null

    var collectedBy: UUID? = null
    var collectedName: String? = null
    var collectedAt: LocalDateTime? = null
    var estimateAt: LocalDateTime? = null// Thời gian dự kiến nhận kết quả của dịch vụ: Tính bằng phút
}

class ExecutionServiceRequest {
    var labAnalyzerId: UUID? = null
    var practiceMethod: UUID? = null
    var registerServiceIds: List<UUID>? = null
}

interface ExecutionRegisterServiceProjection {
    val sid: String
    val serviceGroupId: UUID?
    val serviceGroupCode: String?
    val registerOrderId: String?
    val registerServiceId: String?
    val registerOrderNumber: String?
    val serviceId: UUID?
    val outService: Boolean?
    val lis: Boolean?
    val testParameter: Boolean?
    val separatePrint: Boolean?
    val deptService: UUID?
}