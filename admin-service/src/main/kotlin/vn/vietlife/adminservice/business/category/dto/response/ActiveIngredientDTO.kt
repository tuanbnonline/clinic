package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.ActiveIngredient
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ActiveIngredient}
 */
data class ActiveIngredientDTO(
    val id: UUID? = null,
    val code: String? = null,
    val name: String? = null,
    val description: String? = null,
    val isActive: Boolean? = true,
    val orderNum: Int? = 0,
    val otherName: String? = null,
    val mechanismAction: String? = null,
    val sideEffects: String? = null,
    val atcCode: String? = null
) : Serializable {
    constructor(c: ActiveIngredient) : this(
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        orderNum = c.orderNum,
        otherName = c.otherName,
        mechanismAction = c.mechanismAction,
        sideEffects = c.sideEffects,
        atcCode = c.atcCode,
    )
}