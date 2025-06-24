package vn.vietlife.adminservice.business.category.dto.request

import vn.vietlife.adminservice.business.category.entity.MedicineInteraction

data class SearchMedicineInteractionRequest(
    val medicineId: Long? = null,
    var index: MedicineInteraction.Index? = null,
    var isActive: Boolean? = true,
)
