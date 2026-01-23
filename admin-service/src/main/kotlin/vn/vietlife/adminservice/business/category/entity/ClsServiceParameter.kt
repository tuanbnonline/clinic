package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.LisTypeDataEnumType
import vn.vietlife.core.constant.lis.LisTypeData
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

@ResourceDef(code = "SERVICE_PARAMETER", name = "Chỉ tiêu xét nghiệm")
@Entity
@Table(schema = "system", name = "service_parameter")
@SQLRestriction("is_deleted = FALSE AND is_active = TRUE")
class ClsServiceParameter(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var serviceId: UUID? = null,

    var parameterCode: String? = null,

    var parameterName: String? = null,

    @Type(LisTypeDataEnumType::class)
    @Column(columnDefinition = "lis.type_data")
    var typeData: LisTypeData? = null,

    var description: String? = null,

    var orderNum: Int? = null,

    var siteId: UUID? = null,
) : SoftDeletableEntity()