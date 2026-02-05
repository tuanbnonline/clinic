package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.AdviceTemplate
import vn.vietlife.adminservice.business.category.entity.Category
import java.util.*

data class AdviceTemplateSearchResponse(
    val id: UUID?,
    val specialityId: UUID?,
    val specialityName: String?,
    val advice: String?
) {
    constructor(adviceTemplate: AdviceTemplate?, speciality: Category?) : this(
        adviceTemplate?.id,
        adviceTemplate?.specialityId,
        speciality?.name,
        adviceTemplate?.advice
    )
}