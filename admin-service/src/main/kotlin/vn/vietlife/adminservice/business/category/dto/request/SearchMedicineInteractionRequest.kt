package vn.vietlife.adminservice.business.category.dto.request

import vn.vietlife.adminservice.business.category.entity.MedicineInteraction
import java.util.*

data class SearchMedicineInteractionRequest(
    val medicineId: UUID? = null,
    var index: MedicineInteraction.Index? = null,
    var isActive: Boolean? = true,
)
