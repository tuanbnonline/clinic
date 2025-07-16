package vn.vietlife.adminservice.business.category.dto

data class SearchModel(
    var keyword: String? = "",
    var name: String? = "",
    var code: String? = "",
    var fullName: String? = "",


    //Cho danh mục groupId category và category
    var groupId: Long? = null,

    var serviceGroupId: Long? = null,
    var typeId: Long? = null,

    //Lọc loại gói dịch vụ
    var comboTypeId: Long? = null,

    var isActive: Boolean? = null,

    var protocolId: Long? = null,
) {
}