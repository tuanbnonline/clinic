package vn.vietlife.pharmaservice.business.pharma.dto.request.stockPres


import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.request.StockDocumentPatientRequestDTO
import java.time.LocalDate

data class StockDocumentRetailRequestDTO(
    var code: String? = null,
    var num: String? = null,
    var storageOutId: Long? = null,
    var currencyId: Long? = null,

    var pharmaResourceId: Long? = null,
    var patientId: Long? = null,

    var customerName: String? = null,
    var customerPhone: String? = null,
    var customerGender: Long? = null,
    var customerDob: LocalDate? = null,
    var customerAddId: Long? = null,
    var customerAddText: String? = null,
    var customerFulladd: String? = null,
    var status: StockDocumentStatus? = null,
    var pharmaRequisition: Long? = null,

    var documentPatients: List<StockDocumentPatientRequestDTO> = emptyList(),
)

