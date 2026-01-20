package vn.vietlife.outpatientservice.business.examination.dto.request

import java.util.*

data class PrescriptionHistoriesByRegisterSearch(
    var registerId: UUID,
    var keyword: String? = null,
) {
}
