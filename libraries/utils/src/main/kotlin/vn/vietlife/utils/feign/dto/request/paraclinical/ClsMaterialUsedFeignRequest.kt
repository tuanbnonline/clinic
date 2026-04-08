package vn.vietlife.utils.feign.dto.request.paraclinical

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*


data class ClsMaterialUsedFeignRequest(
    var stockDocumentId: UUID? = null,
    var registerServiceId: UUID? = null,
    var storageOrderId: UUID? = null,
    var storageOutId: UUID? = null,
    var items: MutableList<ClsMaterialsUsedItem> = mutableListOf(),
    var userOrder: UUID? = null,
    var patientId: UUID? = null,
) {

}

data class ClsMaterialsUsedItem(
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
) {
}
