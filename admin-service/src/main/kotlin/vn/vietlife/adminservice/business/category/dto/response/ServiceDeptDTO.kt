package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.ServiceDept
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServiceDept}
 */
data class ServiceDeptDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,
    var siteId: UUID? = null,
    var siteName: String? = null,
    var groupServiceId: UUID? = null,
    var groupServiceName: String? = null,
    var serviceId: UUID? = null,
    var serviceName: String? = null,
    var areaId: UUID? = null,
    var areaName: String? = null,
    var deptId: UUID? = null,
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
        id = c.id,
        isActive = c.isActive,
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