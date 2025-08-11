package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Scope
import vn.vietlife.core.constant.WarehouseType
import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Storage}
 */
data class StorageConfigResponse(
    var siteId: Long? = null,
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean = true,
    var isDeleted: Boolean? = false,
    var orderNum: Int? = 0,
    var storageType: WarehouseType? = null,
    var storageGroup: Long? = null,
    var isBuy: Boolean? = null,
    var areaId: Long? = null,
    var departmentId: Long? = null,
    var scope: Scope? = null,

    var pharmaTypeIds: List<Long> = emptyList(),
    var parentIds: List<Long> = emptyList(),
) : Serializable