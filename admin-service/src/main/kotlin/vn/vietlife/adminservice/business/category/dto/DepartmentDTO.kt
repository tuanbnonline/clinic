package vn.vietlife.adminservice.business.category.dto

import java.util.UUID

class DepartmentSearchRequest {
    var siteId: UUID? = null
    var userId: UUID? = null
}

class DepartmentSearchResponse {
    var id: UUID? = null
    var code: String? = null
    var name: String? = null
}
