package vn.vietlife.outpatientservice.business.register.dto.request.registerpolicy

import java.util.*

data class RegisterPolicyModel(
    var registerId: UUID,
    var patientId: UUID? = null,
    var typePolicy: String? = null,
    var refId: UUID? = null,
    var refValue: String? = null,
) {
}