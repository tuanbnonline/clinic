package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.StockDocumentStatusEnumType
import vn.vietlife.core.config.enum.StockDocumentTypeEnumType
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.core.constant.pharma.StockDocumentType
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.audit.HasSiteIdEntity
import vn.vietlife.utils.audit.HasSiteIdEntityListener
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@ResourceDef(code = "PHARMA_STOCK_DOCUMENT", name = "Chứng từ dược")
@Entity
@Table(schema = "hms", name = "pharma_stock_document")
@EntityListeners(HasSiteIdEntityListener::class)
class StockDocument(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var code: String? = null,
    var num: String? = null,
    var date: LocalDate? = null,
    @Type(value = StockDocumentTypeEnumType::class)
    @Column(columnDefinition = "hms.stock_document_type")
    var type: StockDocumentType? = null,
    var pharmaTypeId: UUID? = null,
    var purposeId: UUID? = null,
    var storageOutId: UUID? = null,
    var deliveryPersonId: UUID? = null,
    var deliveryPerson: String? = null,
    var storageInId: UUID? = null,
    var goodsReceiverId: UUID? = null,
    var goodsReceiver: String? = null,
    var checkerId: UUID? = null,
    var checkerName: String? = null,
    var approverId: UUID? = null,
    var approverName: String? = null,
    var empCreateId: UUID? = null,
    var empCreateName: String? = null,
    var stockOutRequests: Boolean? = null,
    var stockOutForecasts: Boolean? = null,
    var series: String? = null,
    var invoiceNum: String? = null,
    var invoiceDate: LocalDate? = null,
    var timePayment: LocalDate? = null,
    var value: BigDecimal? = null,
    var paymentValue: BigDecimal? = null,
    var vatRate: Double? = null,
    var vatValue: BigDecimal? = null,
    var otherTaxRate: Double? = null,
    var otherTaxValue: BigDecimal? = null,
    var discountRate: Double? = null,
    var discountValue: BigDecimal? = null,
    var currencyId: UUID? = null,
    var primaryStockDocument: String? = null,
    var primaryStockDocumentDate: LocalDate? = null,
    var supplierId: UUID? = null,
    var paymentMethodId: UUID? = null,
    var pharmaResourceId: UUID? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var medicalReportId: UUID? = null,
    var textDescription: String? = null,
    var customerId: UUID? = null,
    var customerName: String? = null,
    var customerPhone: String? = null,
    var customerGender: UUID? = null,
    var customerDob: LocalDate? = null,
    var customerAddId: UUID? = null,
    var customerAddText: String? = null,
    var customerFulladd: String? = null,
    @Type(StockDocumentStatusEnumType::class)
    @Column(columnDefinition = "hms.stock_document_status")
    var status: StockDocumentStatus? = null,
    var isReceived: Boolean? = true,
    var stockDocumentRef: UUID? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    override var siteId: UUID? = null,
    @Transient
    var customerCode: String? = null,
    @Transient
    var items: List<Any>? = null,


    ) : BaseEntity(), HasSiteIdEntity
