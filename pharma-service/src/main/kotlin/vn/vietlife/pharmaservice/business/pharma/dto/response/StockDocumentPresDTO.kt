package vn.vietlife.pharmaservice.business.pharma.dto.response

import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPres
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPres}
 */
data class StockDocumentPresDTO(
    var id: UUID? = null,
    var psdId: UUID? = null,
    var prescriptionId: UUID? = null,
    var doctorId: UUID? = null,
    var registerId: UUID? = null,
    var patientId: UUID? = null
) : Serializable {
    constructor(c: StockDocumentPres) : this(
        id = c.id,
        psdId = c.psdId,
        prescriptionId = c.prescriptionId,
        doctorId = c.doctorId,
        registerId = c.registerId,
        patientId = c.patientId,
    )
}