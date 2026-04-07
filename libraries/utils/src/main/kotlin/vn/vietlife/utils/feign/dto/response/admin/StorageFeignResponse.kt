package vn.vietlife.utils.feign.dto.response.admin

import vn.vietlife.core.constant.Scope
import vn.vietlife.core.constant.WarehouseType
import java.util.*

data class StorageFeignResponse(
    var siteId: UUID? = null,
    var storageType: WarehouseType? = null,
    var storageGroup: UUID? = null,
    var isBuy: Boolean? = null,
    var areaId: UUID? = null,
    var departmentId: UUID? = null,
    var scope: Scope? = null,
    var parentId: UUID? = null,
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
)
