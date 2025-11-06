package vn.vietlife.outpatientservice.business.examination.dto.request

import java.util.UUID

class CancelExamRequest(
    val registerId: UUID,
    val primaryExamId: UUID?,
    val cancelReason: String?
) {
}