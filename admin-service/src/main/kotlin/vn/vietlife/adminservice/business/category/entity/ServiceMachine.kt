package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "sys_service_machine")
class ServiceMachine(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: String? = null,
    var serviceId: String? = null,
    var parameterId: String? = null,
    var machineId: String? = null,
    var machineCode: String? = null,
    var testCode: String? = null,
    var parameterCode: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity() {
}