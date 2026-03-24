package vn.vietlife.outpatientservice.business.register.dto.response.registerservice

import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import java.time.LocalDateTime
import java.util.UUID

data class ExportRegisterServiceCoordinationDTO(

    var index: Int? = 0,
    var registerServiceId: UUID? = null,
    var registerCode: String? = null,
    var registerOrderNumber: String? = null,
    var registerOrderId: UUID? = null,

    var customerName: String? = null,
    var gender: String? = null,

    var age: Long? = null,
    var yearOfBirth: Long? = null,

    var serviceName: String? = null,

    var registerDate: LocalDateTime? = null,
    var registerDateString: String? = null,

    var departmentId: UUID? = null,
    var prioritize: Boolean? = null,
    var prioritizeString: String? = null,

    var waitingTime: Long? = null,

    var dateOfBirth: String? = null,
    var orderAt: String? = null,
    var userOrder: String? = null,

    var serviceGroupId: UUID? = null,
    var serviceId: UUID? = null,

    var icdContent: String? = null,

    var status: RegisterServiceStatus? = null,

    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var registerType: UUID? = null,
    var registerTypeName: String? = null,

    var preliminaryDiagnosis: String? = null,

    var startTime: LocalDateTime? = null,

    var priceType: UUID? = null,
    var priceTypeName: String? = null,

    var pacs: Boolean? = null,

    var userOrderCode: String? = null,
    var examPrescriptionNote: String? = null,

    var departmentName: String? = null,
    var departmentCode: String? = null,

    var pacsCode: String? = null
)
