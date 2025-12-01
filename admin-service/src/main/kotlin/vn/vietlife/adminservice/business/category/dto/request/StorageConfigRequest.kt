package vn.vietlife.adminservice.business.category.dto.request

import jakarta.validation.constraints.NotNull
import vn.vietlife.core.constant.Scope
import vn.vietlife.core.constant.WarehouseType
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.Storage}
 */
data class StorageConfigRequest(
    var siteId: UUID? = null,
    var id: UUID? = null,
    @field:NotNull
    var code: String? = null,
    var name: String? = null,
    var description: String? = null,
    var isActive: Boolean = true,
    var isDeleted: Boolean? = false,
    var orderNum: Int? = 0,
    var storageType: WarehouseType? = null,
    var storageGroup: UUID? = null,
    var isBuy: Boolean? = null,
    var areaId: UUID? = null,
    var departmentId: UUID? = null,
    var scope: Scope? = null,

    var pharmaTypeIds: List<UUID> = emptyList(),
    var parentIds: List<UUID> = emptyList(),
) : Serializable