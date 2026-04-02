package vn.vietlife.adminservice.mobile.business.site.dto.response

import java.util.UUID

data class SearchSiteResponse(

    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var fullName: String? = null,
) {
    companion object {
        fun from(p: SearchSiteProjection): SearchSiteResponse {
            return SearchSiteResponse(
                id = p.getId(),
                code = p.getCode(),
                name = p.getName(),
                fullName = p.getFullName()
            )
        }
    }
}
