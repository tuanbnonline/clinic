package vn.vietlife.outpatientservice.business.lis.prenatal_screening

import com.fasterxml.jackson.annotation.JsonProperty
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import java.time.LocalDateTime
import java.util.*

class TripleTestResultRequest(
    var reportedBy: UUID? = null,
    var signedBy: UUID? = null,
    var deptService: UUID? = null,
    var practiceMethod: UUID? = null,
    var note: String? = null,
    var conclusion: String? = null,
    var description: String? = null,
    var collectedAt: LocalDateTime? = null,
    var signedAt: LocalDateTime? = null,

    @get:JsonProperty("AFP")
    var AFP: String? = null,  // kết quả chất AFP
    @get:JsonProperty("hCG")
    var hCG: String? = null,  // kết quả chất hCG
    @get:JsonProperty("uE3")
    var uE3: String? = null,  // kết quả uE3
    @get:JsonProperty("GA")
    var GA: String? = null, // Tuổi thai (theo siêu âm)
    var risks: List<RiskTestResultItem>? = null,
)

class TripleTestResultResponse(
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
    var attachments: List<TripleAttachmentResponse> = listOf(),

    @get:JsonProperty("AFP")
    var AFP: String? = null,  // kết quả chất AFP
    @get:JsonProperty("hCG")
    var hCG: String? = null,  // kết quả chất hCG
    @get:JsonProperty("uE3")
    var uE3: String? = null,  // kết quả uE3
    @get:JsonProperty("GA")
    var GA: String? = null, // Tuổi thai (theo siêu âm)
    var risks: List<RiskTestResultItem>? = null,
)

class TripleAttachmentResponse {
    var fileName: String? = null
    var fileUrl: String? = null
}