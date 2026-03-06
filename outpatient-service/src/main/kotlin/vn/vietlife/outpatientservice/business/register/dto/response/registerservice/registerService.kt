package vn.vietlife.outpatientservice.business.register.dto.response.registerservice

import java.time.LocalDateTime
import java.util.*

interface RegisterServiceRequestCancelRes {
    val registerServiceId: UUID?
    val registerId: UUID?
    val patientId: UUID?
    val patientName: String?
    val serviceName: String?
    val feeNumber: String?
    val cancelNo: String?
//    val userRequestCancel: String?
//    val requestCancelDate: LocalDateTime?
    val cancelStatus: String?
    val userConfirmRequestCancel: String?
    val confirmCancelDate: String?
    val cancelUserName: String?
    val cancelAt: String?
}