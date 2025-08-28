package vn.vietlife.adminservice.business.category.dto

import java.util.*

class LisServiceSearchRequest {
    var id: List<UUID>? = listOf()
    var keyword: String? = null
    var name: String? = null
    var code: String? = null
    var codes: List<String>? = null
    var fullName: String? = null

    var isLis: Boolean? = null


    //Cho danh mục groupId category và category

    var groupId: UUID? = null
    var groupCode: String? = null

    var groupCodes: List<String>? = listOf()

    var serviceGroupId: UUID? = null
    var typeId: UUID? = null
    var typeCode: String? = null

    //Lọc loại gói dịch vụ
    var comboTypeId: UUID? = null

    var isActive: Boolean? = null

    var protocolId: UUID? = null
}