package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "pharma_template_detail")
class PharmaTemplateDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var pharmaTemplateId: Long? = null,
    var pharmaId: Long? = null,
    var pharmaType: Long? = null,
    var unitId: Long? = null,
    var frequency: Long? = null,
    var quantityPerTime: Int? = null,
    var duration: Int? = null,
    var total: Int? = null,
    var routeId: Long? = null,
    var guide: String? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()