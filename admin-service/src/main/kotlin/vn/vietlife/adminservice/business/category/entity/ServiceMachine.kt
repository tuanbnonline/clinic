package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.UUID

@Entity
@Table(name = "cls_service_machine")
class ServiceMachine : SoftDeletableEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null
    var serviceId: UUID? = null
    var serviceGroupId: UUID? = null
    var machineGroupId: UUID? = null
}
