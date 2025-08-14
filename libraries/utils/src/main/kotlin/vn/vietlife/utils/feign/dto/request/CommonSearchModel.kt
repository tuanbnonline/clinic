package vn.vietlife.utils.feign.dto.request

import java.util.*

class CommonSearchModel(
    val id: UUID? = null,
    val code: String? = null,
    val codes: List<String>? = null,
    val name: String? = null,
)
