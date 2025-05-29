package vn.vietlife.outpatientservice.business.register.dto.response

import vn.vietlife.outpatientservice.business.register.entity.RegisterEntity

/**
 * DTO for {@link vn.vietlife.registerservice.business.register.entity.Register}
 */
data class RegisterCategoryDTO(
    var id: Long? = null,
    var code: String? = null,
) {
}

