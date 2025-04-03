package vn.vietlife.adminservice.business.common.payload

import com.fasterxml.jackson.annotation.JsonInclude
import org.springframework.http.HttpStatus

@JsonInclude(JsonInclude.Include.NON_NULL)
data class BaseResponse(
    val status: ResponseStatus = ResponseStatus.SUCCESS,
    val httpStatusCode: Int = HttpStatus.OK.value(),
    val code: String? = null,
    val message: String? = null,
    val data: Any? = null,
) {
    constructor(data: Any?) : this(
        status = ResponseStatus.SUCCESS,
        httpStatusCode = HttpStatus.OK.value(),
        data = data
    )
}