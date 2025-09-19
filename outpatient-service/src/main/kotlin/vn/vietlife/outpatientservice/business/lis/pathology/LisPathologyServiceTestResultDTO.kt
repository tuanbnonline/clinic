package vn.vietlife.outpatientservice.business.lis.pathology

import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import java.time.LocalDateTime
import java.util.UUID

class LisPathologyServiceTestResultRequest(
    var reportedBy: UUID? = null,
    var signedBy: UUID? = null,
    var deptOrder: UUID? = null,
    var practiceMethod: UUID? = null,
    var note: String? = null,
    var conclusion: String? = null,
    var description: String? = null,
    var status: String? = null,
    var collectedAt: LocalDateTime? = null,
    var signedAt: LocalDateTime? = null,

    var grossDescription: String? = null,
    var microscopicDescription: String? = null,
    var histopathologicalDiagnosis: String? = null,
) {
}

class LisPathologyServiceTestResultResponse(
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

    var grossDescription: String? = null,//mô tả đại thể
    var microscopicDescription: String? = null,//mô tả vi thể
    var histopathologicalDiagnosis: String? = null,//Chẩn đoán mô bệnh học

)