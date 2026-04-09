package vn.vietlife.adminservice.business.category.dto

import vn.vietlife.core.constant.WarehouseType
import java.util.*

data class SearchModel(
    var id: UUID? = null,
    var ids: List<UUID>? = listOf(),
    var keyword: String? = null,
    var name: String? = null,
    var code: String? = null,
    var codes: List<String>? = listOf(),
    var fullName: String? = null,
    var siteId: UUID? = null,

    //Cho danh mục groupId category và category

    var groupId: UUID? = null,
    var groupCode: String? = null,

    var groupCodes: List<String>? = listOf(),

    var serviceGroupId: UUID? = null,
    var typeId: UUID? = null,
    var typeCode: String? = null,

    //Lọc loại gói dịch vụ
    var comboTypeId: UUID? = null,

    var isActive: Boolean? = null,

    var protocolId: UUID? = null,

    var hasPrice: Boolean? = null,
    var priceType: UUID? = null,

    var storageType: WarehouseType? = null,
    var userId: UUID? = null,
    var fromOtherSite: Boolean? = null,

    var specialityId: UUID? = null,

    var categoryId: UUID? = null,
    //Nhan vien
    var departmentId: UUID? = null,
    var positionId: UUID? = null,
    var hrGroupId: UUID? = null,
    var hrStatusId: UUID? = null,
    var resourceId: UUID? = null,

    var alreadyApplied: Boolean? = null,

    )