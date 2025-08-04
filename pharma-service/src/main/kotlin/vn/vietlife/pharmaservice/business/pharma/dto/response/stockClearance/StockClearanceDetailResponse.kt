package vn.vietlife.pharmaservice.business.pharma.dto.response.stockClearance
import vn.vietlife.pharmaservice.business.constant.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockClearanceItemProjection
import vn.vietlife.pharmaservice.business.pharma.entity.StockCouncil
import java.time.LocalDate

//Chi tiết phiếu điều chuyển
data class StockClearanceDetailResponse(
    var id: Long? = null,
    var storageOutId: Long? = null,
    var storageOutName: String? = null,
    var pharmaTypeId: Long? = null,
    var pharmaTypeName: String? = null,
    var deliveryPersonId: Long? = null,
    var deliveryPerson: String? = null,
    var date: LocalDate? = null,
    var createdBy: Long? = null,
    var createdByName: String? = null,


    var status: StockDocumentStatus? = null,
    var note: String? = null,
    var items: List<StockClearanceItemProjection> = emptyList(),
    var stockCouncils: List<StockCouncil> = emptyList(),
    val filePath: String? = null,

    )
