package vn.vietlife.outpatientservice.business.cls.microbiology

import java.time.LocalDateTime

class ClsMicrobiologyServiceTestRequest(
    var reportedBy: Long? = null,
    var signedBy: Long? = null,
    var deptOrder: Long? = null,
    var practiceMethod: Long? = null,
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