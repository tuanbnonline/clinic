package vn.vietlife.adminservice.exception.handler

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice
import vn.vietlife.adminservice.exception.AppException
import vn.vietlife.adminservice.exception.NotFoundException
import vn.vietlife.adminservice.exception.PermissionNotAllowedException
import vn.vietlife.adminservice.exception.ValidateException
import vn.vietlife.adminservice.exception.payload.ErrorPayload


@RestControllerAdvice
class ControllerAdvice {
    private val log = LoggerFactory.getLogger(this::class.java)

    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    @ExceptionHandler(NullPointerException::class)
    fun handleNullPointerException(e: NullPointerException): String {
        log.error(e.message)
        return "Bad request"
    }

    @ExceptionHandler(AppException::class)
    fun handleAppException(ex: AppException): ResponseEntity<ErrorPayload> {
        val status = when (ex) {
            is ValidateException -> HttpStatus.PRECONDITION_FAILED
            is NotFoundException -> HttpStatus.NOT_FOUND
            is PermissionNotAllowedException -> HttpStatus.FORBIDDEN
            else -> HttpStatus.BAD_REQUEST
        }
        return ResponseEntity.status(status).body(ErrorPayload(ex.code, ex.message ?: "", ex.data))
    }
}
