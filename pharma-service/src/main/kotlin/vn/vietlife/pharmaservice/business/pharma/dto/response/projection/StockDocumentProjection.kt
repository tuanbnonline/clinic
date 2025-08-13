package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import com.fasterxml.jackson.annotation.JsonInclude
import vn.vietlife.core.constant.pharma.StockDocumentStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@JsonInclude(JsonInclude.Include.NON_NULL)
interface StockDocumentProjection {
    fun getId(): Long?
    fun getCode(): String?
    fun getNum(): String?
    fun getDate(): LocalDate?
    fun getType(): Short?
    fun getPurposeId(): Long?
    fun getPurposeName(): String?
    fun getPharmaTypeId(): Long?
    fun getPharmaTypeName(): String?
    fun getStorageOutId(): Long?
    fun getStorageOutName(): String?
    fun getDeliveryPersonId(): Long?
    fun getDeliveryPerson(): String?
    fun getStorageInId(): Long?
    fun getStorageInName(): String?
    fun getGoodsReceiverId(): Long?
    fun getGoodsReceiver(): String?
    fun getCheckerId(): Long?
    fun getCheckerName(): String?
    fun getApproverId(): Long?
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
    fun getCurrencyId(): Long?
    fun getPrimaryStockDocument(): String?
    fun getPrimaryStockDocumentDate(): LocalDate?
    fun getSupplierId(): Long?
    fun getSupplierName(): String?
    fun getPaymentMethodId(): Long?
    fun getPharmaResourceId(): Long?
    fun getPatientId(): Long?
    fun getRegisterId(): Long?
    fun getMedicalReportId(): Long?
    fun getTextDescription(): String?
    fun getCustomerId(): Long?
    fun getCustomerName(): String?
    fun getCustomerPhone(): String?
    fun getCustomerGender(): Long?
    fun getCustomerDob(): LocalDate?
    fun getCustomerAddId(): Long?
    fun getCustomerAddText(): String?
    fun getCustomerFulladd(): String?
    fun getStatus(): StockDocumentStatus?
    fun getIsReceived(): Boolean?
    fun getStockDocumentRef(): Long?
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
}