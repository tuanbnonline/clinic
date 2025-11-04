package vn.vietlife.utils.exception

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.FORBIDDEN)
class ForbiddenException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)
