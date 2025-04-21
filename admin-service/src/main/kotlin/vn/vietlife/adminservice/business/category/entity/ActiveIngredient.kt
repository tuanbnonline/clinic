package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_active_ingredient")
class ActiveIngredient(
    var otherName: Long? = null,
    var mechanismAction: String? = null,
    var sideEffects: Boolean = false,
    var atcCode: Long? = null,
) : ACategory(), ICategoryCanDelete {
}