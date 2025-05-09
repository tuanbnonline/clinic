package vn.vietlife.utils.payload

import org.springframework.http.HttpStatus

data class FeignResponse<T>(
    val status: Int = HttpStatus.OK.value(),
    val code: String? = null,
    val message: String? = null,
    val data: T? = null,
)


data class FeignResponsePage<T>(
    val status: Int = HttpStatus.OK.value(),
    val code: String? = null,
    val message: String? = null,
    val data: T? = null,
)
