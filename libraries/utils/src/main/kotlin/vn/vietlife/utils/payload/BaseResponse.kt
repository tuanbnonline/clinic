package vn.vietlife.utils.payload

import org.springframework.http.HttpStatus

data class BaseResponse<T>(
    val status: Int = HttpStatus.OK.value(),
    //TODO: lấy từ enum ResponseCode
    val code: String? = null,
    //TODO: trả về đa ngôn ngữ
    val message: String? = null,
    val data: T? = null,
) {

    constructor(data: T?) : this(
        status = HttpStatus.OK.value(),
        data = data
    )
}