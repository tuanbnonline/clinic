package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.StorageExportStatusEnumType
import vn.vietlife.core.constant.payment.FeeStatus
import vn.vietlife.core.constant.pharma.StorageExportStatus
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentDetailProjection
import vn.vietlife.utils.audit.HasSiteIdEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.math.BigDecimal
import java.util.*

@Entity
@Table(schema = "hms", name = "fee_pharma_detail")
@EntityListeners(value = [HasSiteIdEntityListener::class])
class FeePharmaDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    override var siteId: UUID? = null,
    var feeId: UUID? = null,
    var deptOrderId: UUID? = null,
    var empOrderId: UUID? = null,
    var pharmaId: UUID? = null,
    var unitId: UUID? = null,
    var feeItemPriceType: UUID? = null,
    var feeCurrencyId: UUID? = null,
    var feeCurrencyExcRate: Double? = null,
    var quantity: Double? = null,
    var paymentContent: UUID? = null,
    var feePriceBase: BigDecimal? = null,
    var feePriceSub: BigDecimal? = null,
    var feePriceSubCash: BigDecimal? = null,
    var feePriceCash: BigDecimal? = null,
    var feeTotalRevenue: BigDecimal? = null,
    var feeDiscount: BigDecimal? = null,
    var feeTotalAmount: BigDecimal? = null,
    var feeInsuranceAmount: BigDecimal? = null,
    var feeTotalPaid: BigDecimal? = null,
    var feePaid: BigDecimal? = null,
    var feeOutstandingAmount: BigDecimal? = null,
    var feeRefDoc: UUID? = null,
    @Type(StorageExportStatusEnumType::class)
    @Column(columnDefinition = "hms.storage_export_status")
    var storageStatus: StorageExportStatus? = null,
    //TODO: FeeStatus enum type
    var status: FeeStatus? = null,
) : SoftDeletableEntity(), HasSiteIdEntity {

    companion object {
        fun fromStockDocumentDetailProjection(detail: StockDocumentDetailProjection): FeePharmaDetail {
            return FeePharmaDetail(
                pharmaId = detail.getPharmaId(),
                feeItemPriceType = detail.getPriceTypeId(),
                storageStatus = StorageExportStatus.WAITING_EXPORT,
                status = FeeStatus.PAID,
            )
        }
    }
}