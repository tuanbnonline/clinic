package vn.vietlife.paraclinicalservice.business.dto.request

import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.core.constant.pharma.StockDocumentType
import vn.vietlife.paraclinicalservice.business.entity.ClsMaterialsUsed
import vn.vietlife.paraclinicalservice.business.entity.ClsMaterialsUsedDetail
import vn.vietlife.utils.feign.dto.request.pharma.StockDocumentFeignRequest
import vn.vietlife.utils.feign.dto.request.pharma.StockWastageFeignRequest
import vn.vietlife.utils.feign.dto.request.pharma.StockWastageItemFeignRequest
import vn.vietlife.utils.number.plusMC
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class ClsMaterialUsedRequest(
    var id: UUID? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var priceType: UUID? = null,
    var servicesId: UUID? = null,
    var storageOrderId: UUID? = null,
    var storageOutId: UUID? = null,
    var resultHeaderId: UUID? = null,
    var registerServiceId: UUID? = null,
    var items: MutableList<ClsMaterialsUsedItems> = mutableListOf(),
) {
    fun toClsMaterialsUsed(): ClsMaterialsUsed {
        return ClsMaterialsUsed(
            id = this.id,
            patientId = this.patientId,
            resultHeaderId = this.resultHeaderId,
            storageOrderId = this.storageOrderId,
            storageOutId = this.storageOutId,
            registerServiceId = this.registerServiceId,
        )
    }

    fun toStockDocumentFeignRequest(): StockDocumentFeignRequest {
        return StockDocumentFeignRequest(
            date = LocalDate.now(),
            type = StockDocumentType.X,
            purposeCode = StockDocPurpose.XTH,
            storageOutId = this.storageOutId,
        )
    }

    fun toStockWastageFeignRequest(): StockWastageFeignRequest {
        return StockWastageFeignRequest(
            storageOutId = this.storageOutId,
            date = LocalDate.now(),
            pharmaTypeId = null,
            status = StockDocumentStatus.EXPORTED,
            note = null,
            items = items.map { it.toStockWastageItemFeignRequest(this) },
        )
    }
}

data class ClsMaterialsUsedItems(
    var id: UUID? = null,
    var pharmaId: UUID? = null,
    var unit: UUID? = null,
    var quantityBase: Double? = null,
    var quantity: Double? = null,
    var batchNumber: String? = null,
    var expireDate: LocalDate? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var guide: String? = null,
    var note: String? = null,
    var docRef: UUID? = null,
    var docReceiptId: UUID? = null,
    var noFee: Boolean? = null,
//    @field:NotNull
    var storageStockQuantityId: UUID? = null,
) {
    fun toMaterialsUsedDetail(clsMaterialId: UUID? = null): ClsMaterialsUsedDetail {
        return ClsMaterialsUsedDetail(
            clsMaterialId = clsMaterialId,
            pharmaId = this.pharmaId,
            unit = this.unit,
            quantityBase = this.quantityBase,
            quantity = this.quantity,
            batchNumber = this.batchNumber,
            expireDate = this.expireDate,
            pricePurchase = this.pricePurchase,
            priceCost = this.priceCost,
            guide = this.guide,
            note = this.note,
            docRef = this.docRef,
            noFee = this.noFee,
        )
    }

    fun toStockWastageItemFeignRequest(clsMaterialUsedRequest: ClsMaterialUsedRequest): StockWastageItemFeignRequest {
        return StockWastageItemFeignRequest(
            pharmaId = this.pharmaId,
            unitId = this.unit,
            quantity = this.quantity,
            expireDate = this.expireDate,
            priceSell = this.pricePurchase,
            totalCostValue = (this.pricePurchase ?: BigDecimal.ZERO).plusMC(BigDecimal(this.quantity ?: 0.0)),
            docReceiptId = this.docReceiptId!!,
            docRef = this.docReceiptId!!,
            batchNumber = this.batchNumber!!,
            priceCost = this.priceCost?.toDouble() ?: 0.0,
            pricePurchase = this.pricePurchase ?: BigDecimal.ZERO,

        )
    }
}
