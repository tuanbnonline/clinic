package vn.vietlife.adminservice.business.category.dto

data class SearchModel(
    var id: List<Long>? = null,
    var keyword: String? = null,
    var name: String? = null,
    var code: String? = null,
    var codes: List<String>? = null,
    var fullName: String? = null,


    //Cho danh mục groupId category và category
    var groupId: Long? = null,
    var groupCode: String? = null,

    var serviceGroupId: Long? = null,
    var typeId: Long? = null,
    var typeCode: String? = null,

    //Lọc loại gói dịch vụ
    var comboTypeId: Long? = null,

    var isActive: Boolean? = null,

    var protocolId: Long? = null,
) {
}