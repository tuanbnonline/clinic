package vn.vietlife.utils.feign.dto.response.admin

import java.util.*

data class DepartmentFeignResponse(
    var id: UUID,
    var siteId: UUID? = null,
    var blockId: UUID? = null,
    var typeId: UUID? = null,
    var areaId: UUID? = null,
    var nameEn: String? = null,
    var nameShort: String? = null,
    var parentId: UUID? = null,
    var path: String? = null,
    var managerId: UUID? = null,
)
