package vn.vietlife.sercurity

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode

@ResponseStatus(HttpStatus.FORBIDDEN)
class ForbiddenException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)
