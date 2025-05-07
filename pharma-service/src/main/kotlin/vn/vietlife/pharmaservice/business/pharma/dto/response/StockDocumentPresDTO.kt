package vn.vietlife.pharmaservice.business.pharma.dto.response

import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPres
import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPres}
 */
data class StockDocumentPresDTO(
    var id: Long? = null,
    var psdId: Long? = null,
    var prescriptionId: Long? = null,
    var doctorId: Long? = null,
    var registerId: Long? = null,
    var patientId: Long? = null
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