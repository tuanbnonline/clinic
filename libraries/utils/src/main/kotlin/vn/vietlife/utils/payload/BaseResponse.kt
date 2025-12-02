package vn.vietlife.utils.payload

import org.springframework.http.HttpStatus

data class BaseResponse<T>(
    val status: Int = HttpStatus.OK.value(),
    val code: String? = null,
    val message: String? = null,
    val data: T? = null,
) {

    constructor(data: T?) : this(
        status = HttpStatus.OK.value(),
        data = data
    )
}