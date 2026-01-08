package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "pharma_template_detail")
class PharmaTemplateDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var pharmaTemplateId: UUID? = null,
    var pharmaId: UUID? = null,
    var pharmaType: UUID? = null,
    var unitId: UUID? = null,
    var morningFrequency: UUID? = null,
    var morningQuantityPerTime: Int? = null,
    var noonFrequency: UUID? = null,
    var noonQuantityPerTime: Int? = null,
    var eveningFrequency: UUID? = null,
    var eveningQuantityPerTime: Int? = null,
    var duration: Int? = null,
    var total: Int? = null,
    var routeId: UUID? = null,
    var guide: String? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()