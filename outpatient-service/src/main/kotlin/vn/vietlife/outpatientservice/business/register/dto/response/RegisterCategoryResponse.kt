package vn.vietlife.outpatientservice.business.register.dto.response

import java.util.*

/**
 * DTO for {@link vn.vietlife.registerservice.business.register.entity.Register}
 */
data class RegisterCategoryResponse(
    var id: UUID? = null,
    var code: String? = null,
    var patientId: UUID? = null,
) {
}

