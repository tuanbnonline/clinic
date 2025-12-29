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
import vn.vietlife.utils.feign.dto.request.payment.feepharma.FeePharmaDetailFeignRequest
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
    @Transient
    var pharmaCode: String? = null,
    @Transient
    var pharmaName: String? = null,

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
    var vatPercent: Double? = null,
    var vatValue: BigDecimal? = null,

    ) : SoftDeletableEntity(), HasSiteIdEntity {

    companion object {
        fun fromStockDocumentDetailProjection(detail: StockDocumentDetailProjection): FeePharmaDetail {
            return FeePharmaDetail(
                pharmaId = detail.getPharmaId(),
                pharmaCode = detail.getPharmaCode(),
                pharmaName = detail.getPharmaName(),
                feeItemPriceType = detail.getPriceTypeId(),
                storageStatus = StorageExportStatus.WAITING_EXPORT,
                status = FeeStatus.PAID,
                unitId = detail.getUnitId(),
                feePriceBase = detail.getCostPrice(),
                quantity = detail.getQuantity(),
                feeTotalRevenue = detail.getTotalPurchaseValue(),
                vatValue = detail.getVatValue(),
                vatPercent = detail.getVatRate(),
                feeDiscount = detail.getDiscountValue(),
                feeTotalAmount = detail.getTotalPayment(),
                feePaid = detail.getTotalPayment(),
            )
        }
    }

    fun toFeePharmaDetailFeignRequest(): FeePharmaDetailFeignRequest {
        return FeePharmaDetailFeignRequest(
            id = this.id,
            siteId = this.siteId,
            feeId = this.feeId,
            deptOrderId = this.deptOrderId,
            empOrderId = this.empOrderId,
            pharmaId = this.pharmaId,
            pharmaCode = this.pharmaCode ?: "",
            pharmaName = this.pharmaName ?: "",
            unitId = this.unitId,
            feeItemPriceType = this.feeItemPriceType,
            feeCurrencyId = this.feeCurrencyId,
            feeCurrencyExcRate = this.feeCurrencyExcRate,
            quantity = this.quantity ?: 0.0,
            paymentContent = this.paymentContent,
            feePriceBase = this.feePriceBase,
            feePriceSub = this.feePriceSub,
            feePriceSubCash = this.feePriceSubCash,
            feePriceCash = this.feePriceCash,
            feeTotalRevenue = this.feeTotalRevenue,
            feeDiscount = this.feeDiscount,
            feeTotalAmount = this.feeTotalAmount,
            feeInsuranceAmount = this.feeInsuranceAmount,
            feeTotalPaid = this.feeTotalPaid,
            feePaid = this.feePaid,
            feeOutstandingAmount = this.feeOutstandingAmount,
            feeRefDoc = this.feeRefDoc,
            storageStatus = this.storageStatus,
            status = this.status,
        )
    }
}