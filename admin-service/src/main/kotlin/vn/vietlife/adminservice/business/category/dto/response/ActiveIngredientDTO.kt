package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.ActiveIngredient
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ActiveIngredient}
 */
data class ActiveIngredientDTO(
    val createdAt: LocalDateTime? = null,
    val createdBy: Long? = null,
    val lastUpdatedAt: LocalDateTime? = null,
    val lastUpdatedBy: Long? = null,
    val id: Long? = null,
    val code: String? = null,
    val name: String? = null,
    val description: String? = null,
    val isActive: Boolean? = true,
    val isDeleted: Boolean? = false,
    val orderNum: Int? = 0,
    val otherName: String? = null,
    val mechanismAction: String? = null,
    val sideEffects: String? = null,
    val atcCode: String? = null
) : Serializable {
    constructor(c: ActiveIngredient) : this(
        createdAt = c.createdAt,
        createdBy = c.createdBy,
        lastUpdatedAt = c.lastUpdatedAt,
        lastUpdatedBy = c.lastUpdatedBy,
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        isDeleted = c.isDeleted,
        orderNum = c.orderNum,
        otherName = c.otherName,
        mechanismAction = c.mechanismAction,
        sideEffects = c.sideEffects,
        atcCode = c.atcCode,
    )
}