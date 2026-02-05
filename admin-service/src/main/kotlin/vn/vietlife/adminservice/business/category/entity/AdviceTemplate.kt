package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef
import java.util.UUID

@ResourceDef(code = "ADVICE_TEMPLATE", name = "Danh mục lời khuyên")
@Entity
@Table(schema = "system", name = "sys_advice_template")
class AdviceTemplate(
    var specialityId: UUID? = null,

    @Column(columnDefinition = "TEXT")
    var advice: String? = null,
): ACategory(), ICategoryCanDelete