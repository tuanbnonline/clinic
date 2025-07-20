package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "sys_lis_service_parameter")
class ServiceParameter(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var serviceId: Long? = null,
    var serviceCode: String? = null,
    var parameterCode: String? = null,
    var parameterName: String? = null,
    var unit: String? = null,
    var typeData: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity() {
}