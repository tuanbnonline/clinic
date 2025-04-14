package vn.vietlife.adminservice.business.category.dto.response

import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ActiveIngredient}
 */
data class ActiveIngredientDTO(
    val id: Long? = null,
    val medicineId: Long? = null,
    val activeIngredient: Long? = null,
    val activeIngredientName: Long? = null,
    val medicineName: String? = null,
) : Serializable