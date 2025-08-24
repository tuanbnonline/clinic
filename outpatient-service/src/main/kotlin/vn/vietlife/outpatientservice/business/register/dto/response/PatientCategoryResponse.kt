package vn.vietlife.outpatientservice.business.register.dto.response

import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import java.util.*

data class PatientCategoryResponse(
    var id: UUID? = null,
    var code: String? = null,
    var fullName: String? = null,
) {
    constructor(patient: PatientEntity) : this(
        id = patient.id,
        code = patient.code,
        fullName = patient.fullName,
    )
}