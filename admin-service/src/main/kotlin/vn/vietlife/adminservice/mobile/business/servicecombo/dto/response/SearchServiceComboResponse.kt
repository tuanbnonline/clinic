package vn.vietlife.adminservice.mobile.business.servicecombo.dto.response

import java.util.UUID

data class SearchServiceComboResponse(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
) {
    companion object {
        fun from(p: SearchServiceComboProjection): SearchServiceComboResponse {
            return SearchServiceComboResponse(
                id = p.getId(),
                code = p.getCode(),
                name = p.getName(),
            )
        }
    }
}
