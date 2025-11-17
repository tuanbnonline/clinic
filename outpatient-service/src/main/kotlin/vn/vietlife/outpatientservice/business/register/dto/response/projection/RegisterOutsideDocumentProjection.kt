package vn.vietlife.outpatientservice.business.register.dto.response.projection

import java.util.*

interface RegisterOutsideDocumentProjection {
    var registerOutsideDocumentId: UUID
    var outsideDocumentName: String?
    var attachmentName: String?
    var attachmentUrl: String?
    var attachmentExtension: String?
    var attachmentAt: String?
}