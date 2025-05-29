package vn.vietlife.utils.payload

import org.springframework.http.HttpStatus

data class BaseResponse(
    val status: Int = HttpStatus.OK.value(),
    //TODO: lấy từ enum ResponseCode
    val code: String? = null,
    //TODO: trả về đa ngôn ngữ
    val message: String? = null,
    val data: Any? = null,
) {

    constructor(data: Any?) : this(
        status = HttpStatus.OK.value(),
        data = data
    )
}