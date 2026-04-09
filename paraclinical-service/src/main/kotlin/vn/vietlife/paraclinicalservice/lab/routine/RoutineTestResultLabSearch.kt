package vn.vietlife.paraclinicalservice.lab.routine

import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.lab.shared.dto.AbstractLabSearch
import java.time.LocalDateTime
import java.util.*

class RoutineTestResultLabSearch(

) : AbstractLabSearch()

interface RoutineTestResultSearchResponse {
    var resultHeaderId: UUID?
    val resultHeaderCode: String?
    val resultHeaderStatus: ClsServiceResultHeaderStatus?
    var sid: String?
    var pid: String?
    var patientName: String?
    var phoneNumber: String?
    var serviceGroupId: UUID?
    var serviceGroupCode: String?
    var serviceGroupName: String?
    var registerOrderNumber: String?
    var registerCode: String?
    var registerId: UUID?
    var collectedAt: LocalDateTime?

}