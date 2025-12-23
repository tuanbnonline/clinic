package vn.vietlife.paraclinicalservice.business.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.feign.dto.request.pharma.StockDocumentDetailFeignRequest
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@Entity
@Table(schema = "hms", name = "cls_materials_used_dt")
class ClsMaterialsUsedDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var clsMaterialId: UUID? = null,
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
) : BaseEntity() {
    fun toStockDocumentDetailFeignRequest(): StockDocumentDetailFeignRequest {
        return StockDocumentDetailFeignRequest(
            pharmaId = this.pharmaId,
            batchNumber = this.batchNumber,
            unitId = this.unit,
            requestQuantity = this.quantityBase?.toInt(),
            quantity = this.quantity,
            docReceiptId = this.docRef,
            expireDate = this.expireDate?.atStartOfDay(),
        )
    }
}