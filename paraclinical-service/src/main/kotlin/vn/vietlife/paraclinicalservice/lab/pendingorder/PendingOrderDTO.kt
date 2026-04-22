package vn.vietlife.paraclinicalservice.lab.pendingorder

import vn.vietlife.core.constant.Scope
import vn.vietlife.core.constant.outpatient.RegisterOrderPaymentStatus
import vn.vietlife.core.constant.outpatient.RegisterOrderStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

class PendingOrderSearch(
    var sid: String? = null,
    var registerCode: String? = null,
    var pid: String? = null,
    var patientName: String? = null,
    var fromDateOrder: LocalDate? = null,
    var toDateOrder: LocalDate? = null,
    var serviceGroupIds: List<UUID>? = listOf(),
    var scope: Scope? = null,
    var registerOrderStatuses: Array<String>? = emptyArray(),
    var deptOrders: List<UUID>? = listOf(),
    var deptServices: List<UUID>? = listOf(),
    var requestTypes: List<UUID>? = listOf(),//Loai Tham Kham
    var siteId: UUID? = null,// default current site
) {
    val scopes: List<String>
        get() {
            return when (scope) {
                Scope.BOTH_IN_AND_OUT -> listOf(Scope.BOTH_IN_AND_OUT.name, Scope.INPATIENT.name, Scope.OUTPATIENT.name)
                null -> emptyList()
                else -> listOf(scope!!.name)
            }
        }
}

class PendingRegisterResponse {
    var registerId: UUID? = null
    var registerCode: String? = null
    var patientName: String? = null
    var dateOfBirth: LocalDate? = null
    var phoneNumber: String? = null
    var fullAddress: String? = null
    var orders: List<PendingOrderProjection>? = listOf()
    var emergency: Boolean? = null
}

interface PendingRegisterProjection {
    val registerId: UUID?
    var registerCode: String?
    val patientName: String?
    val dateOfBirth: LocalDate?
    val phoneNumber: String?
    val fullAddress: String?
    val lastOrderAt: LocalDateTime?
    val emergency: Boolean?
}

interface PendingOrderProjection {
    val sid: String?
    val registerId: UUID?
    val registerCode: String?
    val registerOrderId: String?
    val registerOrderNumber: String?
    val outService: Boolean?
    var scope: String?
    val orderAt: LocalDateTime?
    val deptOrder: UUID?
    val deptOrderName: String?
    val userOrder: UUID?
    val userOrderName: String?
    val deptService: UUID?
    val deptServiceName: String?
    val serviceGroupName: String?
    val sampleType: UUID?
    val collectedAt: LocalDateTime?
    val paymentStatus: RegisterOrderPaymentStatus?
    val registerOrderStatus: RegisterOrderStatus?
    val payBefore: Boolean?
}