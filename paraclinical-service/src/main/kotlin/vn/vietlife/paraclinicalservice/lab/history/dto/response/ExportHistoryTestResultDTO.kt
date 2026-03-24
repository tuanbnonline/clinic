package vn.vietlife.paraclinicalservice.lab.history.dto.response

import java.time.LocalDateTime
import java.util.UUID

data class ExportHistoryTestResultDTO(

    var index: Int? = 0,
    var registerOrderNumber: String? = null,
    var orderAt: LocalDateTime? = null,
    var orderAtString: String? = null,
    var serviceName: String? = null,
    var parameterName: String? = null,
    var resultValue: String? = null,
    var unit: String? = null,
    var typeData: String? = null,
    var referenceRange: String? = null,
    var abnormalFlag: String? = null,
    var signedAt: LocalDateTime? = null,
    var signedAtString: String? = null,
    var serviceResultHeaderId: UUID? = null
)
