package vn.vietlife.pharmaservice.business.pharma.dto.response.stockissue

import vn.vietlife.core.constant.pharma.StockDocumentStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class StockIssueDistributedPharmaResponse(
    var id: UUID? = null,
    var storageOutId: UUID? = null,
    var storageOutName: String? = null,
    var storageInId: UUID? = null,
    var storageInName: String? = null,
    var pharmaTypeId: UUID? = null,
    var pharmaTypeName: String? = null,
    var createdBy: UUID? = null,
    var createdByName: String? = null,
    var status: StockDocumentStatus? = null,
    var purposeId: UUID? = null,
    var purposeName: String? = null,
    var note: String? = null,
    var date: LocalDate? = null,

    var details: MutableList<StockIssueDistributedPharmaDetail> = mutableListOf(),
)

data class StockIssueDistributedPharmaDetail(
    var storageId: UUID? = null,
    var pharmaId: UUID? = null,
    var pharmaName: String? = null,
    var unitId: UUID? = null,
    var unitName: String? = null,
    var batchNumber: String? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    //Số lượng điều chuyển
    //Sau khi phân lô sẽ chính là số lượng điều chuyển
    var quantity: Double? = null,
    //Số lượng dự trù
//    var forecastQuantity: Double? = null,
    //Số lượng yêu cầu
    var requestQuantity: Double? = null,
    var expireDate: LocalDate? = null,
    //Tồn kho
    var stockAmount: Double? = null,
    var quantityApproved: Double? = null,
    //Định mức
//    var stockBase: Int? = null,
    var docReceiptId: UUID? = null,
)
