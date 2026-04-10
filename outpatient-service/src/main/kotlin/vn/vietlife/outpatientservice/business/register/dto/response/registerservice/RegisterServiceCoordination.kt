package vn.vietlife.outpatientservice.business.register.dto.response.registerservice

import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import java.time.LocalDateTime
import java.util.*

interface RegisterServiceCoordination {
    val registerServiceId: UUID?
    val registerCode: String?
    val registerOrderNumber: String?
    val registerOrderId: UUID?
    val customerName: String?
    val gender: String?
    val age: Long?
    val yearOfBirth: Long?
    val serviceName: String?
    val registerDate: LocalDateTime?
    val departmentId: UUID?
    val prioritize: Boolean?
    val waitingTime: Long?
    val dateOfBirth: String?
    val orderAt: String?
    val userOrder: String?
    val serviceGroupId: UUID?
    val serviceId: UUID?
    val icdContent: String?
    val status: RegisterServiceStatus
    val patientId: UUID?
    val registerId: UUID?
    val registerType: UUID?
    val registerTypeName: String?
    val preliminaryDiagnosis: String?
    val startTime: LocalDateTime?
    val priceType: UUID?
    val priceTypeName: String?
    val pacs: Boolean?
    val userOrderCode: String?
    val examPrescriptionNote: String?
    val departmentName: String?
    val departmentCode: String?
    val pacsCode: String?
    val flagCheckResultPacsToHis: Boolean?
}