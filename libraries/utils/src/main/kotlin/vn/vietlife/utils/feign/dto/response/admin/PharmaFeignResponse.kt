package vn.vietlife.utils.feign.dto.response.admin

import java.util.*

data class PharmaFeignResponse(
    var id: UUID? = null,
    var name: String? = null,
    var code: String? = null,
    var unitStorageId: UUID? = null,
    var unitUseId: UUID? = null,
)
