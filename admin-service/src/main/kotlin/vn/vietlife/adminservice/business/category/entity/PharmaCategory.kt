package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_pharma_category")
class PharmaCategory(
    pharmaTypeId: Long? = null,
) : ACategory(), ICategoryCanDelete