package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(schema = "system", name = "sys_pharma_type")
class PharmaType : ACategory(), ICategoryCanDelete