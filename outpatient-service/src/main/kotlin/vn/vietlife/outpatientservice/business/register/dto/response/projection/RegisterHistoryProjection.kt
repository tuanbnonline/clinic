package vn.vietlife.outpatientservice.business.register.dto.response.projection

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface RegisterHistoryProjection {
    fun getId(): UUID?
    fun getSiteId(): UUID?
    fun getIndex(): Long?
    fun getCode(): String?
    fun getPatientId(): UUID?
    fun getAge(): Long?
    fun getMonthOld(): Long?
    fun getAddressId(): UUID?
    fun getAddressDetail(): String?
    fun getFullAddress(): String?
    fun getRegisterType(): UUID?
    fun getCustomerType(): UUID?
    fun getGroupPatient(): UUID?
    fun getRegisterDate(): LocalDateTime?
    fun getRequestType(): UUID?
    fun getResourceVisit(): UUID?
    fun getResourceUser(): UUID?
    fun getIsInsurance(): Boolean?
    fun getInsId(): UUID?
    fun getInsNum(): String?
    fun getInsGuarantee(): Boolean?
    fun getInsNote(): String?
    fun getVnInsNum(): String?
    fun getVnInsReg(): String?
    fun getVnInsCode(): String?
    fun getVnInsFrom(): Long?
    fun getVnInsTo(): Long?
    fun getVnInsYear5(): Long?
    fun getVnInsAddress(): Long?
    fun getReason(): String?
    fun getNoFees(): Boolean?

    //Khách khám bệnh:true, lẻ:false
    fun getIsExam(): Long?
    fun getPrioritize(): Boolean?
    fun getRegisterNote(): String?
    fun getPriorityType(): UUID?
    fun getIsAppointment(): Boolean?
    fun getAppointmentId(): UUID?
    fun getStatus(): Short?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
    fun getDeptName(): String?
    fun getDoctorName(): String?
    fun getAppointmentDate(): LocalDate?
    fun getTreatmentConclusion(): String?
    fun getTotalPay(): BigDecimal?
}