package vn.vietlife.paraclinicalservice.business.dto.request

import vn.vietlife.paraclinicalservice.business.entity.ClsMaterialsUsed
import vn.vietlife.paraclinicalservice.business.entity.ClsMaterialsUsedDetail
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class ClsMaterialUsedRequest(
    var id: UUID? = null,
    var storageOrderId: UUID? = null,
    var storageOutId: UUID? = null,
    var resultHeaderId: UUID? = null,
    var items: MutableList<ClsMaterialsUsedItems> = mutableListOf(),
) {
    fun toClsMaterialsUsed(): ClsMaterialsUsed {
        return ClsMaterialsUsed(
            id = this.id,
            resultHeaderId = this.resultHeaderId,
            storageOrderId = this.storageOrderId,
            storageOutId = this.storageOutId,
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
    var noFee: Boolean? = null,
) {
    fun toMaterialsUsedDetail(clsMaterialId: UUID? = null): ClsMaterialsUsedDetail {
        return ClsMaterialsUsedDetail(
            id = this.id,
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
}
