package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_pharma_group")
class PharmaGroup(
    var pharmaTypeId: Long? = null,
) : ACategory(), ICategoryCanDelete