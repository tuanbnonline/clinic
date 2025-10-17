package vn.vietlife.utils.exception

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.NOT_FOUND)
class NotFoundException(code: String, message: String, data: Any? = null) :
    AppException(code, message, data)