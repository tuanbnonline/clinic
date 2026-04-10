package vn.vietlife.paraclinicalservice.lab.result

import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.lab.shared.dto.AbstractLabSearch
import java.time.LocalDateTime
import java.util.*

class ServiceTestResultSearch() : AbstractLabSearch()

interface ServiceTestResultSearchResponse {
    val resultHeaderId: UUID?
    val resultHeaderCode: String?
    val resultHeaderStatus: ClsServiceResultHeaderStatus?
    val sid: String?
    val pid: String?
    var patientName: String?
    var phoneNumber: String?
    val serviceId: UUID?
    var serviceName: String?
    val serviceGroupId: UUID?
    var serviceGroupCode: String?
    var serviceGroupName: String?
    val registerOrderNumber: String?
    val registerCode: String?
    var registerId: UUID?
    val collectedAt: LocalDateTime?
    val orderAt: LocalDateTime?
    val estimateAt: LocalDateTime?
    var type: String?
}