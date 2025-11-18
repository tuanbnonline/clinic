package vn.vietlife.paraclinicalservice.lab.screen.pending_specimen_collection

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class PendingSpecimenCollectionSearch(
    var sid: String? = null,
    var registerCode: String? = null,
    var pid: String? = null,
    var patientName: String? = null,
    var fromDateOrder: LocalDate? = null,
    var toDateOrder: LocalDate? = null,
    var serviceGroupId: UUID? = null,
    var scope: String? = null,
    var deptOrders: List<UUID>? = listOf(),
    var deptServices: List<UUID>? = listOf(),
    var requestType: UUID? = null,
    var siteId: UUID? = null,// default current site
)

interface PendingSpecimenCollectionSearchResponse {
    val sid: String?
    val registerCode: String?
    val patientName: String?
    val dateOfBirth: LocalDate?
    val phoneNumber: String?
    val fullAddress: String?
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
}