package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.ActiveIngredient
import vn.vietlife.adminservice.business.category.entity.MedActiveIngredient
import vn.vietlife.adminservice.business.category.entity.Pharma
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ActiveIngredient}
 */
data class MedActiveIngredientDTO(
    val id: UUID? = null,
    val medicineId: UUID? = null,
    val medicineName: String? = null,
    val activeIngredient: UUID? = null,
    val activeIngredientCode: String? = null,
    val activeIngredientName: String? = null,
    val activeIngredientOtherName: String? = null,
    val major: Boolean? = null,
    val atcCode: String? = null,
    val sideEffects: String? = null,
    val mechanismAction: String? = null,
) : Serializable {
    constructor(c: MedActiveIngredient, activeIngredientName: String?, medicineName: String?) : this(
        id = c.id,
        medicineId = c.medicineId,
        activeIngredient = c.activeIngredient,
        activeIngredientName = activeIngredientName,
        medicineName = medicineName,
    )

    constructor(mai: MedActiveIngredient, m: Pharma, ai: ActiveIngredient) : this(
        id = mai.id,
        medicineId = m.id,
        medicineName = m.name,
        activeIngredient = ai.id,
        major = mai.major,
        activeIngredientCode = ai.code,
        activeIngredientName = ai.name,
        activeIngredientOtherName = ai.otherName,
        atcCode = ai.atcCode,
        sideEffects = ai.sideEffects,
        mechanismAction = ai.mechanismAction,
    )
}