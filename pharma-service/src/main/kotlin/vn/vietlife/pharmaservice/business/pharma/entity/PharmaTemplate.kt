package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.pharmaservice.business.constant.Scope
import vn.vietlife.pharmaservice.business.pharma.constant.PharmaTemplateType
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "pharma_template")
class PharmaTemplate(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var protocolId: UUID? = null,
    var type: PharmaTemplateType? = null,
    var period: String? = null,
    var pharmaType: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var isPrivate: Boolean? = null,
    var scope: Scope? = null,
    var ownerId: UUID? = null,
    var specialityId: UUID? = null,
    var remind: String? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()