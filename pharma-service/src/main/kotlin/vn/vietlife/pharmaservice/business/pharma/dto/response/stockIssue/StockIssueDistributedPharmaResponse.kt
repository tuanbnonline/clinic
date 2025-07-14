package vn.vietlife.pharmaservice.business.pharma.dto.response.stockIssue

import vn.vietlife.pharmaservice.business.constant.StockDocumentStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

data class StockIssueDistributedPharmaResponse(
    var id: Long? = null,
    var storageOutId: Long? = null,
    var storageOutName: String? = null,
    var storageInId: Long? = null,
    var storageInName: String? = null,
    var pharmaTypeId: Long? = null,
    var pharmaTypeName: String? = null,
    var createdBy: Long? = null,
    var createdByName: String? = null,
    var status: StockDocumentStatus? = null,
    var purposeId: Long? = null,
    var purposeName: String? = null,
    var note: String? = null,
    var date: LocalDate? = null,

    var details: MutableList<StockIssueDistributedPharmaDetail> = mutableListOf(),
)

data class StockIssueDistributedPharmaDetail(
    var storageId: Long? = null,
    var pharmaId: Long? = null,
    var pharmaName: String? = null,
    var unitId: Long? = null,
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
    var expireDate: LocalDateTime? = null,
    //Tồn kho
    var stockAmount: Int? = null,
    var quantityApproved: Int? = null,
    //Định mức
//    var stockBase: Int? = null,
)
