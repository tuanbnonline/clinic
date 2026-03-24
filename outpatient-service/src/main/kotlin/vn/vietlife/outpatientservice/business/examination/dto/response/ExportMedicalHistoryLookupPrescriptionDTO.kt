package vn.vietlife.outpatientservice.business.examination.dto.response

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

data class ExportMedicalHistoryLookupPrescriptionDTO(

    var index: Int? = 0,
    var siteId: UUID? = null,
    var siteName: String? = null,
    var registerId: UUID? = null,
    var registerCode: String? = null,
    var examId: UUID? = null,
    var examCode: String? = null,
    var type: String? = null,
    var typeName: String? = null,
    var prescriptionId: UUID? = null,
    var prescriptionCode: String? = null,
    var prescriptionDate: LocalDateTime? = null,
    var prescriptionDateString: String? = null,
    var prescriptionStatus: String? = null,
    var examStatus: String? = null,
    var doctorId: UUID? = null,
    var doctorName: String? = null,
    var dispensingDate: LocalDateTime? = null,
    var dispenserId: UUID? = null,
    var dispenserName: String? = null,

    var pharmaId: UUID? = null,
    var pharmaName: String? = null,
    var pharmaQuantity: BigDecimal? = null,
    var pharmaUnitUseId: UUID? = null,
    var pharmaUnitUseName: String? = null
)
