package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Scope
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Service}
 */
data class ServiceDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdateAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean = true,
    var isDeleted: Boolean = false,
    var orderNum: Int? = 0,
    var codeAccounting: String? = null,
    var codeMoh: String? = null,
    var codeVnIns: String? = null,
    var codeVnInsPrice: String? = null,
    var shortName: String? = null,
    var vnInsName: String? = null,
    var serviceGroupId: Long? = null,
    var serviceGroupName: String? = null,
    var serviceGroupCode: String? = null,
    var unit: Long? = null,
    var unitName: String? = null,
    var onTheSpot: Boolean? = null,
    var typeProcedureSurgery: Long? = null,
    var typeProcedureSurgeryName: String? = null,
    var timeProcess: Int? = null,
    var scope: Scope? = null
) : Serializable