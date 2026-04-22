package vn.vietlife.outpatientservice.business.register.dto.response.registerservice

import com.fasterxml.jackson.annotation.JsonInclude
import vn.vietlife.core.constant.outpatient.RegisterOrderType
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.payment.FeeStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@JsonInclude(JsonInclude.Include.NON_NULL)
interface RegisterServiceProjection {
    fun getId(): UUID?
    fun getSiteId(): UUID?
    fun getRegNum(): String?
    fun getRegisterCode(): String?
    fun getRegisterDate(): LocalDate?

    fun getPatientId(): UUID?
    fun getPatientCode(): String?
    fun getPatientName(): String?
    fun getPatientAddressId(): UUID?
    fun getPatientAddressName(): String?
    fun getRegisterId(): UUID?
    fun getExamId(): UUID?
    fun getRegisterOrderNumber(): String?
    fun getRegisterOrderId(): UUID?
    fun getOrderType(): RegisterOrderType?
    fun getServiceTypeId(): UUID?
    fun getServiceTypeCode(): String?
    fun getServiceTypeName(): String?
    fun getServiceGroupId(): UUID?
    fun getServiceGroupCode(): String?
    fun getServiceGroupName(): String?
    fun getServiceId(): UUID?
    fun getTypePriceId(): UUID?
    fun getPriceTypeName(): String?
    fun getPriceId(): UUID?
    fun getPrice(): BigDecimal?
    fun getQuantity(): Int?
    fun getCost(): BigDecimal?
    fun getIsPayBefore(): Boolean?
    fun getIsCombo(): Boolean?
    fun getComboId(): UUID?
    fun getComboPrice(): BigDecimal?
    fun getIsCancel(): Boolean?
    fun getIsVnIns(): Boolean?
    fun getVnInsRate(): Double?
    fun getVnInsPay(): BigDecimal?
    fun getPay(): BigDecimal?
    fun getDeptOrder(): UUID?
    fun getUserOrder(): UUID?
    fun getAreaId(): UUID?
    fun getDeptService(): UUID?
    fun getDeptType(): UUID?
    fun getDeptTypeName(): String?
    fun getUserService(): UUID?
    fun getUserServiceName(): String?
    fun getAdditionalFee(): BigDecimal?
    fun getFeeId(): UUID?

    fun getStatus(): RegisterServiceStatus?
    fun getFeeStatus(): FeeStatus?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?

    fun getGenderName(): String?
    fun getDateOfBirth(): LocalDate?
    fun getServiceName(): String?
    fun getDeptName(): String?
    fun getDeptServiceName(): String?
    fun getCreatedAt(): LocalDateTime?
    fun getTypeProcedureSurgeryName(): String?
    fun getUnitName(): String?
    fun getIsPrimaryExamination(): Boolean?
    fun getIsFilm(): Boolean?

    fun getPrimaryDoctorName(): String?
    fun getPrimaryNurseName(): String?
    fun getUserOrderName(): String?
    fun getUnregisteredConsumable(): Boolean?


    fun getServiceResultId(): UUID?
    fun getServiceResultStatus(): String?
    fun getServiceResultSignedAt(): LocalDateTime?
    fun getServiceResultSignedByName(): String?
    fun getExamNumber(): String?

    fun getAllowCancel(): Boolean?
    fun getRequestCancel(): Boolean?
    fun getNotResult(): Boolean?

    fun getEmergency(): Boolean?
}