package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "lis_service_parameter")
class LisServiceParameter(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,

    var serviceId: UUID? = null,

    var servicesCode: String? = null,

    var parameterCode: String? = null,

    var parameterName: String? = null,

    var unit: String? = null,

    var typeData: String? = null,

    var description: String? = null,

    var isActive: Boolean = true,

    var isDeleted: Boolean = false
) : BaseEntity()