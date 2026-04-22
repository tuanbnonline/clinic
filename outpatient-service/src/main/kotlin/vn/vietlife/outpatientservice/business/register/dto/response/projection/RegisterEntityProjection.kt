package vn.vietlife.outpatientservice.business.register.dto.response.projection

import vn.vietlife.core.constant.outpatient.RegisterStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface RegisterEntityProjection {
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
    fun getVnInsFrom(): LocalDate?
    fun getVnInsTo(): LocalDate?
    fun getVnInsYear5(): LocalDate?
    fun getVnInsAddress(): String?
    fun getReason(): UUID?
    fun getReasonName(): String?
    fun getNoFees(): Boolean?
    fun getIsExam(): Boolean?
    fun getPrioritize(): Boolean?
    fun getRegisterNote(): String?
    fun getPriorityType(): UUID?
    fun getIsAppointment(): Boolean?
    fun getAppointmentId(): UUID?
    fun getStatus(): RegisterStatus?
    fun getIsActive(): Boolean?
    fun getIsDeleted(): Boolean?
    fun getRegisterEmpId(): UUID?
    fun getVisitType(): UUID?

    //    fun getStatusId(): UUID?
    fun getPersonalDocType(): UUID?
    fun getPersonalDocNumber(): String?
    fun getPersonalDocDateStart(): LocalDate?
    fun getPersonalDocDateEnd(): LocalDate?
    fun getPersonalDocIssuedBy(): String?
    fun getRelativeId(): UUID?

    fun getDocTypeCode(): String?
    fun getDiagnosis(): String?
    fun getResourceCooperate(): UUID?

    fun getInternalDoctorId(): UUID?
    fun getInternalSiteId(): UUID?

    fun getEmergency(): Boolean?
}