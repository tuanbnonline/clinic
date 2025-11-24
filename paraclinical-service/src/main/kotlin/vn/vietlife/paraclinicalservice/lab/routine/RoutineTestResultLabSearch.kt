package vn.vietlife.paraclinicalservice.lab.routine

import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.lab.shared.dto.AbstractLabSearch
import java.time.LocalDateTime
import java.util.*

class RoutineTestResultLabSearch(
    var sid: String? = null,
    var isOutService: Boolean = false,
): AbstractLabSearch()

interface RoutineTestResultSearchResponse {
    var resultHeaderId: UUID?
    val resultHeaderCode: String?
    val resultHeaderStatus: ClsServiceResultHeaderStatus?
    var sid: String?
    var pid: String?
    var patientName: String?
    var serviceGroupId: UUID?
    var serviceGroupCode: String?
    var serviceGroupName: String?
    var registerOrderNumber: String?
    var registerCode:String?
    var collectedAt: LocalDateTime?
}