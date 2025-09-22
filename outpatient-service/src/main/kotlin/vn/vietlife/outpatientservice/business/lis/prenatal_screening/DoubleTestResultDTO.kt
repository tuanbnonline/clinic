package vn.vietlife.outpatientservice.business.lis.prenatal_screening

import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import java.time.LocalDateTime
import java.util.*

class DoubleTestResultRequest(
    var reportedBy: UUID? = null,
    var signedBy: UUID? = null,
    var deptService: UUID? = null,
    var practiceMethod: UUID? = null,
    var note: String? = null,
    var conclusion: String? = null,
    var description: String? = null,
    var collectedAt: LocalDateTime? = null,
    var signedAt: LocalDateTime? = null,

    var FbHCG: String? = null, //kết quả chất Fb-HCG
    var PAPPA: String? = null, //kết quả chất PAPP-A
    var NT: String? = null, //kết quả độ mờ da gays
    var GA: String? = null, // Tuổi thai (theo siêu âm)
    var risks: List<RiskTestResultItem>? = null,
)

class DoubleTestResultResponse(
    var sid: String? = null,
    var reportedBy: UUID? = null,
    var signedBy: UUID? = null,
    var deptOrder: UUID? = null,
    var practiceMethod: UUID? = null,
    var note: String? = null,
    var conclusion: String? = null,
    var description: String? = null,
    var status: ClsServiceResultHeaderStatus? = null,
    var collectedAt: LocalDateTime? = null,
    var signedAt: LocalDateTime? = null,
    var attachments: List<DoubleAttachmentResponse> = listOf(),

    var FbHCG: String? = null, //kết quả chất Fb-HCG
    var PAPP_A: String? = null, //kết quả chất PAPP-A
    var NT: String? = null, //kết quả độ mờ da gays
    var GA: String? = null, // Tuổi thai (theo siêu âm)
    var risks: List<RiskTestResultItem>? = null,
)

class DoubleAttachmentResponse {
    var fileName: String? = null
    var fileUrl: String? = null
}
