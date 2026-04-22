package vn.vietlife.paraclinicalservice.lab.material_use.dto.request

import java.time.LocalDate
import java.util.*

data class SearchServiceUnregisteredMaterialUsedRequest(
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var serviceId: UUID? = null,
) {
}