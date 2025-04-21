package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.MedActiveIngredient
import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ActiveIngredient}
 */
data class MedActiveIngredientDTO(
    val id: Long? = null,
    val medicineId: Long? = null,
    val activeIngredient: Long? = null,
    val activeIngredientName: String? = null,
    val medicineName: String? = null,
) : Serializable {
    constructor(c: MedActiveIngredient, activeIngredientName: String?, medicineName: String?) : this(
        id = c.id,
        medicineId = c.medicineId,
        activeIngredient = c.activeIngredient,
        activeIngredientName = activeIngredientName,
        medicineName = medicineName,
    )
}