package vn.vietlife.paraclinicalservice.lab.specimen_receiption

import jakarta.validation.constraints.NotNull
import java.time.LocalDateTime
import java.util.*


interface PrescribedServiceReceptionResponse {
    val sid: String?
    val serviceId: UUID?
    val serviceCode: String?
    val serviceName: String?
    val serviceGroupCode: String?
    val registerOrderNumber: String?
    val registerOrderId: String?
    val registerServiceId: String?
    val extraRegisterOrderId: UUID?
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
