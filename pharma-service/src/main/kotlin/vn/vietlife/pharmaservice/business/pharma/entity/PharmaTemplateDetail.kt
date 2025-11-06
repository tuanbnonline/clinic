package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "pharma_template_detail")
class PharmaTemplateDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var pharmaTemplateId: UUID? = null,
    var pharmaId: UUID? = null,
    var pharmaType: UUID? = null,
    var unitId: UUID? = null,
    var frequencyQuantity: Int? = null,
    var frequency: UUID? = null,
    var quantityPerTime: Int? = null,
    var duration: Int? = null,
    var total: Int? = null,
    var routeId: UUID? = null,
    var guide: String? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()