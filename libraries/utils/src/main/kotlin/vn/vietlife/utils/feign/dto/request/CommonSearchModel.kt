package vn.vietlife.utils.feign.dto.request

class CommonSearchModel(
    val id: Long? = null,
    val code: String? = null,
    val codes: List<String>? = null,
    val name: String? = null,
)
