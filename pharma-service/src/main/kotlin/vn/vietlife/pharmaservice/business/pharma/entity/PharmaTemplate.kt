package vn.vietlife.pharmaservice.business.pharma.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.PharmaTemplateTypeEnumType
import vn.vietlife.core.config.enum.ScopeEnumType
import vn.vietlife.core.constant.Scope
import vn.vietlife.core.constant.pharma.PharmaTemplateType
import vn.vietlife.sercurity.resource.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@ResourceDef(code = "PHARMA_TEMPLATE", name = "Phiếu dược mẫu")
@Entity
@Table(schema = "hms", name = "pharma_template")
class PharmaTemplate(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var protocolId: UUID? = null,
    @Type(value = PharmaTemplateTypeEnumType::class)
    @Column(columnDefinition = "hms.pharma_template_type")
    var type: PharmaTemplateType? = null,
    var period: String? = null,
    var pharmaType: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var isPrivate: Boolean? = null,
    @Type(value = ScopeEnumType::class)
    @Column(columnDefinition = "hms.scope")
    var scope: Scope? = null,
    var ownerId: UUID? = null,
    var specialityId: UUID? = null,
    var remind: String? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()