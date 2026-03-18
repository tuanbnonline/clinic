package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import com.fasterxml.jackson.annotation.JsonInclude
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.core.constant.pharma.StockDocumentType
import vn.vietlife.core.constant.pharma.StorageExportStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@JsonInclude(JsonInclude.Include.NON_NULL)
interface StockDocumentProjection {
    fun getId(): UUID?
    fun getCode(): String?
    fun getPresCode(): String?
    fun getNum(): String?
    fun getDate(): LocalDate?
    fun getType(): StockDocumentType?
    fun getPurposeId(): UUID?
    fun getPurposeName(): String?
    fun getPharmaTypeId(): UUID?
    fun getPharmaTypeName(): String?
    fun getStorageOutId(): UUID?
    fun getStorageOutName(): String?
    fun getDeliveryPersonId(): UUID?
    fun getDeliveryPerson(): String?
    fun getStorageInId(): UUID?
    fun getStorageInName(): String?
    fun getGoodsReceiverId(): UUID?
    fun getGoodsReceiver(): String?
    fun getCheckerId(): UUID?
    fun getCheckerName(): String?
    fun getApproverId(): UUID?
    fun getApproverName(): String?
    fun getSeries(): String?
    fun getInvoiceNum(): String?
    fun getValue(): BigDecimal?
    fun getPaymentValue(): BigDecimal?
    fun getVatRate(): Double?
    fun getVatValue(): BigDecimal?
    fun getOtherTaxRate(): Double?
    fun getOtherTaxValue(): BigDecimal?
    fun getDiscountRate(): Double?
    fun getDiscountValue(): BigDecimal?
    fun getCurrencyId(): UUID?
    fun getPrimaryStockDocument(): String?
    fun getPrimaryStockDocumentDate(): LocalDate?
    fun getSupplierId(): UUID?
    fun getSupplierName(): String?
    fun getPaymentMethodId(): UUID?
    fun getPharmaResourceId(): UUID?
    fun getPatientId(): UUID?
    fun getRegisterId(): UUID?
    fun getMedicalReportId(): UUID?
    fun getTextDescription(): String?
    fun getCustomerId(): UUID?
    fun getCustomerName(): String?
    fun getCustomerPhone(): String?
    fun getCustomerGender(): UUID?
    fun getCustomerDob(): LocalDate?
    fun getCustomerAddId(): UUID?
    fun getCustomerAddText(): String?
    fun getCustomerFulladd(): String?
    fun getStatus(): StockDocumentStatus?
    fun getIsReceived(): Boolean?
    fun getStockDocumentRef(): UUID?
    fun getStockDocumentRefCode(): String?
    fun getNote(): String?
    fun getStockOutRequests(): Boolean?
    fun getStockOutForecasts(): Boolean?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
    fun getCreatedAt(): LocalDateTime?
    fun getCreatedBy(): String?
    fun getLastUpdatedAt(): LocalDateTime?
    fun getLastUpdateBy(): String?
    fun getNumberOfGoods(): Int?
    fun getTotalPriceCost(): BigDecimal?
    fun getTotalCostValue(): BigDecimal?
    fun getTotalPayment(): BigDecimal?
    fun getPatientCode(): String?
    fun getAlreadyPaid(): Boolean?
    fun getStorageExportStatus(): StorageExportStatus?
    fun getServiceId(): String?
    fun getServiceName(): String?
    fun getUserOrderName(): String?
    fun getStorageOrderName(): String?
    fun getEmpCreateId(): UUID?
    fun getEmpCreateName(): String?
    fun getInvoiceDate(): LocalDate?
}