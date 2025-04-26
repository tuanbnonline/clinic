package vn.vietlife.utils.exception.handler

import jakarta.validation.ConstraintViolationException
import org.springframework.http.HttpStatus
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.exception.PermissionNotAllowedException
import vn.vietlife.utils.exception.ValidateException
import vn.vietlife.utils.payload.BaseResponse


@RestControllerAdvice
class ControllerAdvice {

    @ExceptionHandler(NullPointerException::class)
    fun handleNullPointerException(e: NullPointerException): BaseResponse {
        return BaseResponse(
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
            status = status.value(),
            message = ex.message,
            data = ex.data,
            code = ex.code
        )
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationExceptions(ex: MethodArgumentNotValidException): BaseResponse {
        val errors = ex.bindingResult.allErrors.associate {
            val fieldName = (it as FieldError).field
            val errorMessage = it.defaultMessage
            fieldName to errorMessage
        }
        return BaseResponse(
            status = HttpStatus.PRECONDITION_FAILED.value(),
            message = "Not valid",
            data = errors,
            code = "MethodArgumentNotValidException",
        )
    }

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolationExceptions(ex: ConstraintViolationException): BaseResponse {
        val errors = ex.constraintViolations.associate {
            it.propertyPath to it.message
        }
        return BaseResponse(
            status = HttpStatus.PRECONDITION_FAILED.value(),
            message = "Not valid",
            data = errors,
            code = "ConstraintViolationException",
        )
    }
}
