package vn.vietlife.pharmaservice.business.pharma.dto.request.stockwastage

import vn.vietlife.utils.feign.dto.request.outpatient.ExamPrescriptionItem
import vn.vietlife.utils.feign.dto.request.paraclinical.ClsMaterialsUsedItem
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class StockWastageRegisterServicesRequest(
    var registerServices: List<RegisterServiceInfo> = emptyList(),
    val general: StockWastageRegisterServicesGeneral? = null,
    var items: List<StockWastageRegisterServicesItem> = emptyList(),
)

data class StockWastageRegisterServicesItem(
    var pharmaType: UUID? = null,
    var registerType: UUID? = null,
    var priceType: UUID? = null,
    var storageId: UUID? = null,
    var pharmaId: UUID? = null,
    var quantity: Double? = null,
    var quantityBase: Double? = null,
    var unit: UUID? = null,
    var batchNumber: String? = null,
    var pricePurchase: BigDecimal? = null,
    var priceCost: BigDecimal? = null,
    var docReceiptId: UUID? = null,
    var docRef: UUID? = null,
    var priceSell: BigDecimal? = null,
    var expireDate: LocalDate? = null,
    var noFee: Boolean? = null,
    var guide: String? = null,
    var note: String? = null,
) {
    fun toClsMaterialsUsedItems(): ClsMaterialsUsedItem {
        return ClsMaterialsUsedItem(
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
            docReceiptId = this.docReceiptId,
            noFee = this.noFee,
        )
    }

    fun toExamPrescriptionItem(): ExamPrescriptionItem {
        return ExamPrescriptionItem(
            itemId = this.pharmaId,
            unitUse = this.unit,
            totalQty = this.quantity?.toLong(),
            guideUseText = this.guide,
            note = this.note,
            batchNumber = this.batchNumber,
            expireDate = this.expireDate,
            price = this.pricePurchase?.toDouble(),
            totalAmount = (pricePurchase ?: 0.0).toDouble() * (quantity ?: 0.0),
            isFree = this.noFee,
        )
    }
}

data class StockWastageRegisterServicesGeneral(
    var storageId: UUID? = null,
    var pharmaTypeId: UUID? = null,
)

data class RegisterServiceInfo(
    var serviceTypeCode: String? = null,
    var registerServiceId: UUID? = null,
    var registerId: UUID? = null,
    var patientId: UUID? = null,
    var examId: UUID? = null,
)