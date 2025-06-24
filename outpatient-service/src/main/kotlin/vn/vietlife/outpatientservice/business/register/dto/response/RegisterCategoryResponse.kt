package vn.vietlife.outpatientservice.business.register.dto.response

/**
 * DTO for {@link vn.vietlife.registerservice.business.register.entity.Register}
 */
data class RegisterCategoryResponse(
    var id: Long? = null,
    var code: String? = null,
    var patientId: Long? = null,
) {
}

