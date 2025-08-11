package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.StockDocumentStatusEnumType
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.constant.StockDocumentType
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(name = "pharma_stock_document")
class StockDocument(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var code: String? = null,
    var num: String? = null,
    var date: LocalDate? = null,
    var type: StockDocumentType? = null,
    var pharmaTypeId: Long? = null,
    var purposeId: Long? = null,
    var storageOutId: Long? = null,
    var deliveryPersonId: Long? = null,
    var deliveryPerson: String? = null,
    var storageInId: Long? = null,
    var goodsReceiverId: Long? = null,
    var goodsReceiver: String? = null,
    var checkerId: Long? = null,
    var checkerName: String? = null,
    var approverId: Long? = null,
    var approverName: String? = null,
    var stockOutRequests: Boolean? = null,
    var stockOutForecasts: Boolean? = null,
    var series: String? = null,
    var invoiceNum: String? = null,
    var value: BigDecimal? = null,
    var paymentValue: BigDecimal? = null,
    var vatRate: Double? = null,
    var vatValue: BigDecimal? = null,
    var otherTaxRate: Double? = null,
    var otherTaxValue: BigDecimal? = null,
    var discountRate: Double? = null,
    var discountValue: BigDecimal? = null,
    var currencyId: Long? = null,
    var primaryStockDocument: String? = null,
    var primaryStockDocumentDate: LocalDate? = null,
    var supplierId: Long? = null,
    var paymentMethodId: Long? = null,
    var pharmaResourceId: Long? = null,
    var patientId: Long? = null,
    var registerId: Long? = null,
    var medicalReportId: Long? = null,
    var textDescription: String? = null,
    var customerId: Long? = null,
    var customerName: String? = null,
    var customerPhone: String? = null,
    var customerGender: Long? = null,
    var customerDob: LocalDate? = null,
    var customerAddId: Long? = null,
    var customerAddText: String? = null,
    var customerFulladd: String? = null,
    @Type(StockDocumentStatusEnumType::class)
    @Column(columnDefinition = "stock_document_status")
    var status: StockDocumentStatus? = null,
    var isReceived: Boolean? = null,
    var stockDocumentRef: Long? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,

    @Transient
    var customerCode: String? = null,
    @Transient
    var items: List<Any>? = null,

    ) : BaseEntity()
