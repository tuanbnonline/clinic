package vn.vietlife.outpatientservice.business.register.dto.response.registerservice

import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.payment.FeeStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface RegisterServiceFunctionalTestResponse {
    val registerServiceId: UUID?
    val registerOrderNumber: String?
    val registerCode: String?
    val patientName: String?
    val gender: String?
    val dateOfBirth: LocalDate?
    val deptOrder: String?
    val createdAt: LocalDateTime?
    val groupService: String?
    val serviceName: String?
    val requestType: String?
    val deptService: String?
    val resourceVisit: String?
    val resourceUser: String?
    val status: RegisterServiceStatus

    //        get() = RegisterServiceStatus.PENDING_EXECUTION
    val feeStatus: FeeStatus
    val film: Boolean?
    val hasMaterialsUsed: Boolean?
    val allowCancel: Boolean?
    val requestCancel: Boolean?
    val emergency: Boolean?
}