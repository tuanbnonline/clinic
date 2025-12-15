package vn.vietlife.paraclinicalservice.lab.other

import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.lab.shared.dto.AbstractLabSearch
import java.time.LocalDateTime
import java.util.*

class OtherTestResultLabSearch(
) : AbstractLabSearch()

interface OtherResultSearchResponse {
    val resultHeaderId: UUID?
    val resultHeaderCode: String?
    val resultHeaderStatus: ClsServiceResultHeaderStatus
    val sid: String?
    val serviceId: UUID?
    var serviceName: String?
    val pid: String?
    var patientName: String?
    val serviceGroupId: UUID?
    var serviceGroupCode: String?
    val registerOrderNumber: String?
    val collectedAt: LocalDateTime?
    val registerCode: String
}