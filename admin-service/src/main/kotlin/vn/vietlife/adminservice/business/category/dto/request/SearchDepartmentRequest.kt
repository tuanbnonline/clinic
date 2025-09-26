package vn.vietlife.adminservice.business.category.dto.request

import com.fasterxml.jackson.annotation.JsonIgnore
import java.util.*

data class SearchDepartmentRequest(
    var typeId: UUID? = null,
    var typeCode: String? = null,
    @JsonIgnore
    var siteId: UUID? = null,
    var serviceId: UUID? = null,
)
