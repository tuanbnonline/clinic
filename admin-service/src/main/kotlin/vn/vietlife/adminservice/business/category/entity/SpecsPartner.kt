package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_specs_partner")
class SpecsPartner(
    var specCode: Long? = null,
) : ACategory(), ICategoryCanDelete {
}