package vn.vietlife.utils.feign.dto.response.admin

import java.util.*

data class ServiceFeignResponse(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
)
