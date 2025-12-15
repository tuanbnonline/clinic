package vn.vietlife.pharmaservice.business.pharma.dto.response.stockdrugdisposal

import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDrugDisposalItemProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockCouncil
import vn.vietlife.utils.feign.dto.response.file.AttachmentFeignResponse
import java.time.LocalDate
import java.util.*

//Chi tiết phiếu điều chuyển
data class StockDrugDisposalDetailResponse(
    var id: UUID? = null,
    var storageOutId: UUID? = null,
    var storageOutName: String? = null,
    var pharmaTypeId: UUID? = null,
    var pharmaTypeName: String? = null,
    var deliveryPersonId: UUID? = null,
    var deliveryPerson: String? = null,
    var date: LocalDate? = null,
    var createdBy: UUID? = null,
    var createdByName: String? = null,
    var attachment: AttachmentFeignResponse? = null,


    var status: StockDocumentStatus? = null,
    var note: String? = null,
    var items: List<StockDrugDisposalItemProjection> = emptyList(),
    var stockCouncils: List<StockCouncil> = emptyList(),
    val filePath: String? = null,

    )
