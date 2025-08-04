package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Storage
import vn.vietlife.core.constant.WarehouseType
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Storage}
 */
data class StorageDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: Long? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdatedBy: Long? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    var orderNum: Int? = 0,
    var siteId: Long? = null,
    var siteName: String? = null,
    var storageType: WarehouseType? = null,
    var storageGroup: Long? = null,
    var isBuy: Boolean? = null,
    var areaId: Long? = null,
    var areaName: String? = null,
    var departmentId: Long? = null,
    var departmentName: String? = null,
) : Serializable {
    constructor(c: Storage, siteName: String?, areaName: String?, departmentName: String?) : this(
        createdAt = c.createdAt,
        createdBy = c.createdBy,
        lastUpdatedAt = c.lastUpdatedAt,
        lastUpdatedBy = c.lastUpdatedBy,
        id = c.id,
        code = c.code,
        name = c.name,
        description = c.description,
        isActive = c.isActive,
        isDeleted = c.isDeleted,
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
    )
}