package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.util.*

@Entity
@Table(schema = "system", name = "sys_guideline")
data class Guideline(
    var protocolId: UUID? = null,

    @Column(columnDefinition = "TEXT")
    var content: String? = null,
) : ACategory(), ICategoryCanDelete