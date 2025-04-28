package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "sys_pharma_class")
class PharmaClass(
    pharmaTypeId: Long? = null,
) : ACategory(), ICategoryCanDelete