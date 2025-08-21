package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Storage
import vn.vietlife.core.constant.WarehouseType
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Storage}
 */
data class StorageDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var orderNum: Int? = 0,
    var siteId: UUID? = null,
    var siteName: String? = null,
    var storageType: WarehouseType? = null,
    var storageGroup: UUID? = null,
    var storageGroupName: String? = null,
    var isBuy: Boolean? = null,
    var areaId: UUID? = null,
    var areaName: String? = null,
    var departmentId: UUID? = null,
    var departmentName: String? = null,
    var isDefault: Boolean? = null,
) : Serializable {
    @JvmOverloads
    constructor(
        c: Storage,
        siteName: String?,
        areaName: String?,
        departmentName: String?,
        isDefault: Boolean = false,
        storageGroupName: String? = null,
    ) : this(
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        orderNum = c.orderNum,
        siteId = c.siteId,
        siteName = siteName,
        storageType = c.storageType,
        storageGroup = c.storageGroup,
        isBuy = c.isBuy,
        areaId = c.areaId,
        areaName = areaName,
        departmentId = c.departmentId,
        departmentName = departmentName,
        isDefault = isDefault,
        storageGroupName = storageGroupName,
    )
}