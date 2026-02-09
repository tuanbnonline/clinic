package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef

@ResourceDef(code = "ACTIVE_INGREDIENT", name = "Hoạt chất")
@Entity
@Table(schema = "system", name = "sys_active_ingredient")
class ActiveIngredient(
    var otherName: String? = null,
    var mechanismAction: String? = null,
    var sideEffects: String? = null,
    var atcCode: String? = null,
    @Transient
    var index: Int? = 0,
    @Transient
    var activeStatus: String? = null,
) : ACategory(), ICategoryCanDelete