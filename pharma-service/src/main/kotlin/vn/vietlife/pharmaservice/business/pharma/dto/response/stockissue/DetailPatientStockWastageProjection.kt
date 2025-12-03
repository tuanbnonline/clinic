package vn.vietlife.pharmaservice.business.pharma.dto.response.stockissue

import java.util.*

interface DetailPatientStockWastageProjection {


    var registerId: UUID?
    var patientName: String?
    var patientId: UUID?
    var quantity: Double?
    var stockDocumentCode: String?

}
