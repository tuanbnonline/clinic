package vn.vietlife.utils.exception

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.BAD_REQUEST)
class ValidationException(code: String, message: String, data: Any? = null) : AppException(code, message, data)
