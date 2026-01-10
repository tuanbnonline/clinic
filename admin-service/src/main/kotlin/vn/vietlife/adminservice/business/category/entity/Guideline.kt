package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@ResourceDef(code = "GUIDELINE", name = "Danh mục Guideline")
@Entity
@Table(schema = "system", name = "sys_guideline")
data class Guideline(
    var protocolId: UUID? = null,

    @Column(columnDefinition = "TEXT")
    var content: String? = null,
) : ACategory(), ICategoryCanDelete