package vn.vietlife.adminservice.business.category.dto

data class SearchModel(
    var keyword: String? = null,
    var name: String? = null,
    var code: String? = null,
    var fullName: String? = null,


    //Cho danh mục group category và category
    var groupCode: String? = null,

    var serviceGroupId: Long? = null,
) {
}