package vn.vietlife.adminservice.business.common.payload

import org.springframework.http.HttpStatus

data class BaseResponse(
    val status: Int = HttpStatus.OK.value(),
    val code: String? = null,
    val message: String? = null,
    val data: Any? = null,
) {
    constructor(data: Any?) : this(
        status = HttpStatus.OK.value(),
        data = data
    )
}