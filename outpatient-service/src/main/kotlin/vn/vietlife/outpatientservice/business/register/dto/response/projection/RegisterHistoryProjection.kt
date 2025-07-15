package vn.vietlife.outpatientservice.business.register.dto.response.projection

import vn.vietlife.outpatientservice.business.register.constants.ExaminationStatus
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

interface RegisterHistoryProjection {
    fun getId(): Long?
    fun getSiteId(): Long?
    fun getIndex(): Long?
    fun getCode(): String?
    fun getPatientId(): Long?
    fun getAge(): Long?
    fun getMonthOld(): Long?
    fun getAddressId(): Long?
    fun getAddressDetail(): String?
    fun getFullAddress(): String?
    fun getRegisterType(): Long?
    fun getCustomerType(): Long?
    fun getGroupPatient(): Long?
    fun getRegisterDate(): LocalDateTime?
    fun getRequestType(): Long?
    fun getResourceVisit(): Long?
    fun getResourceUser(): Long?
    fun getIsInsurance(): Boolean?
    fun getInsId(): Long?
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
    fun getPriorityType(): Long?
    fun getIsAppointment(): Long?
    fun getAppointmentId(): Long?
    fun getStatus(): ExaminationStatus?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
    fun getDeptName(): String?
    fun getDoctorName(): String?
    fun getAppointmentDate(): LocalDate?
    fun getTotalPay(): BigDecimal?
}