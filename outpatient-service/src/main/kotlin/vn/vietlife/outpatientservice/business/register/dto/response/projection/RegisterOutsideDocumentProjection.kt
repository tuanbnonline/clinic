package vn.vietlife.outpatientservice.business.register.dto.response.projection

import java.time.LocalDateTime
import java.util.*

interface RegisterOutsideDocumentProjection {
    val id: UUID?
    val outsideDocument: UUID?
    val outsideDocumentName: String?
    val registerId: UUID?
    val createdAt: LocalDateTime?

}