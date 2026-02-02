package vn.vietlife.paraclinicalservice.lab.shared.dto

import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.core.constant.paraclinical.ResultSource
import vn.vietlife.utils.feign.dto.response.file.AttachmentFeignResponse
import java.time.LocalDateTime
import java.util.*

abstract class ResultHeaderRequest {
    var resultSource: ResultSource? = null
    var reportedBy: UUID? = null
    var signedBy: UUID? = null
    var deptService: UUID? = null
    var practiceMethod: UUID? = null
    var conclusion: String? = null
    var description: String? = null
    var attachmentIds: Set<UUID>? = null
}

open class ResultHeaderResponse {
    var resultHeaderId: UUID? = null
    var registerOrderId: UUID? = null
    var resultSource: ResultSource? = null
    var reportedBy: UUID? = null
    var signedBy: UUID? = null
    var practiceMethod: UUID? = null
    var conclusion: String? = null
    var description: String? = null
    var resultHeaderStatus: ClsServiceResultHeaderStatus? = null
    var sampleTypeName: String? = null
    var collectedAt: LocalDateTime? = null
    var signedAt: LocalDateTime? = null
    var attachments: List<AttachmentFeignResponse> = listOf()
}