package vn.vietlife.paraclinicalservice.lab.screen.dto

import java.util.*

class OtherTestResultSearch(
    var registerCode: String? = null,
    var registerOrderNumber: String? = null,
    var resultHeaderCode: String? = null,
    var serviceGroupCode: MutableList<String>? = mutableListOf(),
    var resultHeaderStatuses: Array<String>? = emptyArray()
)

interface OtherResultSearchResponse {
    val resultHeaderId: UUID?
    val resultHeaderCode: String?
    val serviceId: UUID?
    var serviceName: String?
    val pid: String?
    var patientName: String?
    val serviceGroupId: UUID?
    var serviceGroupCode: String?
    val registerOrderNumber: String?
}