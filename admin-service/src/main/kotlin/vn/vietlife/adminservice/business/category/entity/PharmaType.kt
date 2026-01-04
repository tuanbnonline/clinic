package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef

@ResourceDef(code = "PHARMA_TYPE", name = "Loại dược")
@Entity
@Table(schema = "system", name = "sys_pharma_type")
class PharmaType : ACategory(), ICategoryCanDelete