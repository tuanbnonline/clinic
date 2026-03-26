package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.FeeTypeEnumType
import vn.vietlife.core.constant.payment.FeeType
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockpres.PayPresRequest
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockDocumentProjection
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.HasSiteIdEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalTime
import java.util.*

@ResourceDef(code = "FEE_PHARMA", name = "Phiếu thu dược")
@Entity
@Table(schema = "hms", name = "fee_pharma")
@EntityListeners(value = [HasSiteIdEntityListener::class])
class FeePharma(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    override var siteId: UUID? = null,
    @Type(FeeTypeEnumType::class)
    @Column(columnDefinition = "hms.fee_type")
    var feeType: FeeType? = null,
    var feeNumber: String? = null,
    var pid: UUID? = null,
    var registerId: UUID? = null,
    var registerNum: String? = null,
    var feeDate: LocalDate? = null,
    var feeTime: LocalTime? = null,
    var feeDept: UUID? = null,
    var feeEmp: UUID? = null,
    var feeRefundDate: LocalDate? = null,
    var feeRefundTime: LocalTime? = null,
    var feeRefundEmp: UUID? = null,
    var feeRefund: BigDecimal? = null,
    var feePaymentDate: LocalDate? = null,
    var feePaymentTime: LocalTime? = null,
    var feePaymentDept: UUID? = null,
    var feePaymentEmp: UUID? = null,
    var feePaymentTotal: BigDecimal? = null,
    var feePaymentVat: BigDecimal? = null,
    var feePayment: BigDecimal? = null,
    var feePaymentMethodId: UUID? = null,
    var feePaymentCurrency: UUID? = null,
    var feePaymentExcRate: Double? = 1.0,
    var feeStatus: Int? = null,
    var isCancel: Boolean? = false,
    var isRefund: Boolean? = false,
    var feeIdx: Int? = null,
    var isVat: Boolean? = false,
    var vatSeries: String? = null,
    var vatNumber: String? = null,
    var vatTax: String? = null,
    var vatName: String? = null,
    var vatAddress: String? = null,
    var vatDate: LocalDate? = null,
    var vatTime: LocalTime? = null,
    var vatEmp: UUID? = null,
    var registerTypeId: UUID? = null,
    var feeRefDocument: UUID? = null,
    var customerCardId: UUID? = null,
    var voucherId: UUID? = null,
    var feeDiscountId: UUID? = null,
    var feeDiscount: BigDecimal? = null,
    var isInsurance: Boolean? = null,
    var feeInsPayment: BigDecimal? = null,
    var feeVnInsPay: BigDecimal? = null,
    var patientPay: BigDecimal? = null,
    var patientLeftover: BigDecimal? = null,
    var feeCash: BigDecimal? = null,
    var outstandingAmount: BigDecimal? = null,
    var shiftId: UUID? = null,
    var isMembercard: Boolean? = null,
    var isVoucher: Boolean? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity(), HasSiteIdEntity {
    companion object {
        fun fromStockDocumentProjection(stockDocument: StockDocumentProjection): FeePharma {
            return FeePharma(
                feeType = FeeType.P,
                feeNumber = "FeeNumber",
                pid = stockDocument.getId(),
                registerId = stockDocument.getRegisterId(),
                feeDate = LocalDate.now(),
                feeTime = LocalTime.now(),
            )
        }

        fun fromPayPresRequest(request: PayPresRequest): FeePharma {
            return FeePharma(
                feeType = FeeType.P,
                pid = request.patientId,
//                registerId = stockDocument.getRegisterId(),
                feeDate = LocalDate.now(),
                feeTime = LocalTime.now(),
                patientPay = request.patientPay,
                feePaymentTotal = request.feePaymentTotal,
                feePaymentVat = request.feePaymentVat,
                feeDiscount = request.feeDiscount,
                feePayment = request.feePayment,
                feePaymentEmp = request.feePaymentEmp,
                description = request.description,
//                feePaymentMethodId = request.feePaymentMethodId,
                patientLeftover = request.patientLeftover,
                vatTax = request.buyerTaxCode,
            )
        }
    }
}