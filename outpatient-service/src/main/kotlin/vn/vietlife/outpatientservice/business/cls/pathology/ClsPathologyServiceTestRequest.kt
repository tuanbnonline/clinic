package vn.vietlife.outpatientservice.business.cls.pathology

import vn.vietlife.outpatientservice.business.cls.entity.NonspecificInflammationLevel
import vn.vietlife.outpatientservice.business.cls.entity.SpecificInflammationType
import vn.vietlife.outpatientservice.business.cls.entity.ViralInflammationType
import java.time.LocalDateTime

class ClsPathologyServiceTestRequest(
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