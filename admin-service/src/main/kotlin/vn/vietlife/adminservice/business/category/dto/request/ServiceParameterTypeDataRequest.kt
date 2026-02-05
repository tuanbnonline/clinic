package vn.vietlife.adminservice.business.category.dto.request

import java.util.UUID

class ServiceParameterTypeDataRequest {
    var parameterIds: Array<UUID>? = arrayOf()
    var serviceIds: Array<UUID>? = arrayOf()
}