package vn.vietlife.outpatientservice.business.cls.pathology

import vn.vietlife.outpatientservice.business.cls.entity.NonspecificInflammationLevel
import vn.vietlife.outpatientservice.business.cls.entity.SpecificInflammationType
import vn.vietlife.outpatientservice.business.cls.entity.ViralInflammationType
import java.time.LocalDateTime

class ClsPathologyServiceTestResponse(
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

    var grossDescription: String? = null,//mô tả đại thể
    var microscopicDescription: String? = null,//mô tả vi thể
    var histopathologicalDiagnosis: String? = null,//Chẩn đoán mô bệnh học

)