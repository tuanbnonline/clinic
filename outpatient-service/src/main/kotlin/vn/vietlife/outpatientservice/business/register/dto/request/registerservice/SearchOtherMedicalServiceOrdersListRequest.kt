package vn.vietlife.outpatientservice.business.register.dto.request.registerservice

import vn.vietlife.core.constant.payment.FeeStatus
import java.util.UUID

data class SearchOtherMedicalServiceOrdersListRequest(
    var serviceTypeIds: List<UUID> = listOf(
        UUID.fromString("1adcfb84-9cd3-4bdf-b5f9-7124939d043a"),
        UUID.fromString("44917b10-4981-4744-bab7-524eb26e2a21"),
        UUID.fromString("75b2bd7e-238d-4521-bf87-c10a0ca89328"),
        UUID.fromString("e4f0b1fe-90d1-4093-8e68-aef63646d8a7"),
        UUID.fromString("eb3d9e15-be97-4dd3-b302-4b49efcede2a")
    ),
    var patientCode: String? = null,
    var registerCode: String? = null,
    var patientFullName: String? = null,
    var serviceId: UUID? = null,
    var userOrderName: String? = null,
    var feeStatus: FeeStatus? = null,
) {
    fun normalize(): SearchOtherMedicalServiceOrdersListRequest = apply {
        if (patientCode?.isBlank() == true) patientCode = null
        if (registerCode?.isBlank() == true) registerCode = null
        if (patientFullName?.isBlank() == true) patientFullName = null
        if (userOrderName?.isBlank() == true) userOrderName = null
    }
}
