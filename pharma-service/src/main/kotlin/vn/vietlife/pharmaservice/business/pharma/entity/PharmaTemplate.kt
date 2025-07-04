package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import vn.vietlife.pharmaservice.business.pharma.constant.PharmaTemplateType
import vn.vietlife.pharmaservice.business.pharma.constant.Scope
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "pharma_template")
class PharmaTemplate(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var protocolId: Long? = null,
    var type: PharmaTemplateType? = null,
    var period: String? = null,
    var pharmaType: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var isPrivate: Boolean? = null,
    var scope: Scope? = null,
    var ownerId: Long? = null,
    var specialityId: Long? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()