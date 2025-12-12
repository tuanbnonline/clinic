package vn.vietlife.adminservice.business.category.dto.request

import java.util.*

data class SearchPharmaRequestDTO(
    var keyword: String? = null,
    var isInactive: Boolean? = null,
    var pharmaTypeId: UUID? = null,
    var pharmaGroupId: UUID? = null,
    var activePharmaIngredient: String? = null,
    var strength: String? = null,
    var name: String? = null,
    var code: String? = null,
    var id: UUID? = null,
)
