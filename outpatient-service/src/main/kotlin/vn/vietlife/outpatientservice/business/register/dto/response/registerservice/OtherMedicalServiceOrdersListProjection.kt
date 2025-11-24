package vn.vietlife.outpatientservice.business.register.dto.response.registerservice

import java.time.LocalDateTime
import java.util.UUID

interface OtherMedicalServiceOrdersListProjection {
    fun getRegisterServiceId(): UUID?
    fun getRegisterCode(): String?
    fun getPatientFullName(): String?
    fun getGenderName(): String?
    fun getRegisterTypeName(): String?
    fun getResourceVisitName(): String?
    fun getPhoneNumber(): String?
    fun getServiceName(): String?
    fun getRegisterOrderNumber(): String?
    fun getEmpUserOrderName(): String?
    fun getRegisterServiceCreateAt(): LocalDateTime?
    fun getRegisterServiceStatus(): String?
    fun getRegisterServiceFeeStatus(): String?
    fun getFeeNumber(): String?
    fun getFeeId(): String?
    fun getConfirmAt(): LocalDateTime?
    fun getUserConfirmName(): String?
    fun getRegisterId(): UUID?
    fun getServiceComboCustomerId(): UUID?
}

