package vn.vietlife.paraclinicalservice.lab.shared.dto

import java.time.LocalDate

abstract class AbstractLabSearch {
    var fromCollectedAt: LocalDate? = null
    var toCollectedAt: LocalDate? = null
    var patientName: String? = null
    var registerCode: String? = null
    var resultHeaderCode: String? = null
    var registerOrderNumber: String? = null
    var serviceGroupCodes: MutableList<String>? = mutableListOf()
    var resultHeaderStatuses: Array<String>? = emptyArray()
    var sid: String? = null
    var isOutService: Boolean = false
}