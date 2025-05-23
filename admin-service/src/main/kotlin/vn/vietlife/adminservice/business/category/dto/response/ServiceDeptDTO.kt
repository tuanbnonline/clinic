package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.ServiceDept
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServiceDept}
 */
data class ServiceDeptDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean = true,
    var isDeleted: Boolean = false,
    var orderNum: Int? = 0,
    var siteId: Long? = null,
    var siteName: String? = null,
    var groupServiceId: Long? = null,
    var groupServiceName: String? = null,
    var serviceId: Long? = null,
    var serviceName: String? = null,
    var areaId: Long? = null,
    var areaName: String? = null,
    var deptId: Long? = null,
    var deptName: String? = null,
) : Serializable {
    constructor(
        c: ServiceDept,
        siteName: String?,
        groupServiceName: String?,
        serviceName: String?,
        areaName: String?,
        deptName: String?
    ) : this(
        createdAt = c.createdAt,
        createdBy = c.createdBy,
        lastUpdatedAt = c.lastUpdatedAt,
        lastUpdateBy = c.lastUpdatedBy,
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        isDeleted = c.isDeleted,
        orderNum = c.orderNum,
        siteId = c.siteId,
        siteName = siteName,
        groupServiceId = c.groupServiceId,
        groupServiceName = groupServiceName,
        serviceId = c.serviceId,
        serviceName = serviceName,
        areaId = c.areaId,
        areaName = areaName,
        deptId = c.deptId,
        deptName = deptName,
    )
}