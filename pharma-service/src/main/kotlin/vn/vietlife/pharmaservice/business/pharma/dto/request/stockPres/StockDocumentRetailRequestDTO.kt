package vn.vietlife.pharmaservice.business.pharma.dto.request.stockPres


import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.request.StockDocumentPatientRequestDTO
import java.time.LocalDate
import java.util.*

data class StockDocumentRetailRequestDTO(
    var code: String? = null,
    var num: String? = null,
    var storageOutId: UUID? = null,
    var currencyId: UUID? = null,

    var pharmaResourceId: UUID? = null,
    var patientId: UUID? = null,

    var customerName: String? = null,
    var customerPhone: String? = null,
    var customerGender: UUID? = null,
    var customerDob: LocalDate? = null,
    var customerAddId: UUID? = null,
    var customerAddText: String? = null,
    var customerFulladd: String? = null,
    var status: StockDocumentStatus? = null,
    var pharmaRequisition: Long? = null,

    var documentPatients: List<StockDocumentPatientRequestDTO> = emptyList(),
)

