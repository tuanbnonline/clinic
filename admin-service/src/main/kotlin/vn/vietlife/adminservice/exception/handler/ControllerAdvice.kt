package vn.vietlife.adminservice.exception.handler

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import vn.vietlife.adminservice.business.common.payload.BaseResponse
import vn.vietlife.adminservice.business.common.payload.ResponseStatus
import vn.vietlife.adminservice.exception.AppException
import vn.vietlife.adminservice.exception.NotFoundException
import vn.vietlife.adminservice.exception.PermissionNotAllowedException
import vn.vietlife.adminservice.exception.ValidateException


@RestControllerAdvice
class ControllerAdvice {
    private val log = LoggerFactory.getLogger(this::class.java)

    @ExceptionHandler(NullPointerException::class)
    fun handleNullPointerException(e: NullPointerException): BaseResponse {
        return BaseResponse(
            ResponseStatus.ERROR,
            HttpStatus.BAD_REQUEST.value(),
            code = "nullPointerException",
            e.message,
            null,
        )
    }

    @ExceptionHandler(AppException::class)
    fun handleAppException(ex: AppException): BaseResponse {
        val status = when (ex) {
            is ValidateException -> HttpStatus.PRECONDITION_FAILED
            is NotFoundException -> HttpStatus.NOT_FOUND
            is PermissionNotAllowedException -> HttpStatus.FORBIDDEN
            else -> HttpStatus.BAD_REQUEST
        }
        return BaseResponse(
            status = ResponseStatus.ERROR,
            httpStatusCode = status.value(),
            message = ex.message,
            data = ex.data,
            code = ex.code
        )
    }
}
