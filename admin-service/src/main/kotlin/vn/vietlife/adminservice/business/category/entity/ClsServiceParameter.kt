package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import org.hibernate.annotations.SQLRestriction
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

    var unit: String? = null,

    var typeData: String? = null,

    var description: String? = null,

    var orderNum: Int? = null,
) : SoftDeletableEntity()