package vn.vietlife.adminservice.mobile.business.dto.request

data class SearchSiteRequest(
    var code: String? = null,
    var name: String? = null,
    var isActive: Boolean? = null,
)
