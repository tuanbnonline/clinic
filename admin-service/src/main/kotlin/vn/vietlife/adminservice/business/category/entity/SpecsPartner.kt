package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef

@ResourceDef(code = "SPECS_PARTNER", name = "Đối tác chuyên khoa")
@Entity
@Table(schema = "system", name = "sys_specs_partner")
class SpecsPartner : ACategory(), ICategoryCanDelete