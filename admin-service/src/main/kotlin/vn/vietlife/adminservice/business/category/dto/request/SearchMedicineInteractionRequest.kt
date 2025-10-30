package vn.vietlife.adminservice.business.category.dto.request

import vn.vietlife.adminservice.business.category.entity.MedicineInteraction
import vn.vietlife.core.constant.admin.MedicineInteractionIndex
import java.util.*

data class SearchMedicineInteractionRequest(
    val medicineId: UUID? = null,
    var index: MedicineInteractionIndex? = null,
    var isActive: Boolean? = true,
)
