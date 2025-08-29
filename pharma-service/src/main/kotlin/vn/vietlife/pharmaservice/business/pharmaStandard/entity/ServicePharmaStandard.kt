package vn.vietlife.pharmaservice.business.pharmaStandard.entity

import jakarta.persistence.*
import vn.vietlife.core.constant.Scope
import vn.vietlife.utils.audit.BaseEntity
import vn.vietlife.utils.exception.ErrorCode
import java.util.*

@Entity
@Table(name = "service_pharma_standard")
@ErrorCode("SPS")
class ServicePharmaStandard(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var serviceId: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var scope: Scope? = null,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity() {
}