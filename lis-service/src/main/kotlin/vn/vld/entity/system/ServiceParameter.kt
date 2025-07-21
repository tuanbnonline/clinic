package vn.vld.entity.system

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "sys_lis_service_parameter", schema = "system")
class ServiceParameter (
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var serviceId: Long? = null,

    var servicesCode: String? = null,

    var parameterCode: String? = null,

    var parameterName: String? = null,

    var unit: String? = null,

    var typeData: String? = null,

    var description: String? = null,

    var isActive: Boolean = true,

    var isDeleted: Boolean = false
): BaseEntity()