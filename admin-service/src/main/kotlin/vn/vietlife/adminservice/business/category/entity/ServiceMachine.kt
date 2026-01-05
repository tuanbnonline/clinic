package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

@ResourceDef(code = "SERVICE_MACHINE", name = "Máy dịch vụ")
@Entity
@Table(schema = "system", name = "service_machine")
class ServiceMachine : SoftDeletableEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null
    var serviceId: UUID? = null
    var serviceGroupId: UUID? = null
    var machineGroupId: UUID? = null
}
