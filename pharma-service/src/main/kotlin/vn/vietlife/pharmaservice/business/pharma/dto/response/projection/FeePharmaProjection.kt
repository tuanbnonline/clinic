package vn.vietlife.pharmaservice.business.pharma.dto.response.projection

import com.fasterxml.jackson.annotation.JsonInclude
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.*

@JsonInclude(JsonInclude.Include.NON_NULL)
interface FeePharmaProjection {
    fun getId(): UUID?
    fun getSiteId(): UUID?
    fun getFeeType(): String?
    fun getFeeNumber(): String?
    fun getPid(): UUID?
    fun getRegisterId(): UUID?
    fun getRegisterNum(): String?
    fun getFeeDate(): LocalDate?
    fun getFeeTime(): LocalTime?
    fun getFeeDept(): UUID?
    fun getFeeEmp(): UUID?
    fun getFeeRefundDate(): LocalDate?
    fun getFeeRefundTime(): LocalTime?
    fun getFeeRefundEmp(): UUID?
    fun getFeeRefund(): BigDecimal?
    fun getFeePaymentDate(): LocalDate?
    fun getFeePaymentTime(): LocalTime?
    fun getFeePaymentDept(): UUID?
    fun getFeePaymentEmp(): UUID?
    fun getFeePaymentEmpName(): String?
    fun getFeePaymentTotal(): BigDecimal?
    fun getFeePaymentVat(): BigDecimal?
    fun getFeePayment(): BigDecimal?
    fun getFeePaymentMethodId(): UUID?
    fun getFeePaymentCurrency(): UUID?
    fun getFeePaymentExcRate(): Double?
    fun getFeeStatus(): Int?
    fun getIsCancel(): Boolean?
    fun getIsRefund(): Boolean?
    fun getFeeIdx(): Int?
    fun getIsVat(): Boolean?
    fun getVatSeries(): String?
    fun getVatNumber(): String?
    fun getVatTax(): String?
    fun getVatName(): String?
    fun getVatAddress(): String?
    fun getVatDate(): LocalDate?
    fun getVatTime(): LocalTime?
    fun getVatEmp(): UUID?
    fun getRegisterTypeId(): UUID?
    fun getFeeRefDocument(): UUID?
    fun getCustomerCardId(): UUID?
    fun getVoucherId(): UUID?
    fun getFeeDiscountId(): UUID?
    fun getFeeDiscount(): BigDecimal?
    fun getIsInsurance(): Boolean?
    fun getFeeInsPayment(): BigDecimal?
    fun getFeeVnInsPay(): BigDecimal?
    fun getPatientPay(): BigDecimal?
    fun getPatientLeftover(): BigDecimal?
    fun getFeeCash(): BigDecimal?
    fun getOutstandingAmount(): BigDecimal?
    fun getShiftId(): UUID?
    fun getIsMembercard(): Boolean?
    fun getIsVoucher(): Boolean?
    fun getDescription(): String?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?

    fun getRegisterCode(): String?
    fun getPrescriptionCode(): String?
    fun getPatientCode(): String?
    fun getPatientName(): String?
    fun getPatientGender(): String?
    fun getPatientDob(): LocalDate?
    fun getPatientAddress(): String?
    fun getCreatedAt(): LocalDateTime?
    fun getDoctorName(): String?
    fun getStockDocumentId(): UUID?
    fun getStockDocumentCode(): String?
}