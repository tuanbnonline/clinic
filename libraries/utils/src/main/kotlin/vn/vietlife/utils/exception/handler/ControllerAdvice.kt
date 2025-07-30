package vn.vietlife.utils.exception.handler

import jakarta.validation.ConstraintViolationException
import org.springframework.http.HttpStatus
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ExceptionService
import vn.vietlife.utils.payload.BaseResponse


@RestControllerAdvice
class ControllerAdvice(
    private val exceptionService: ExceptionService
) {

//    @ExceptionHandler(NullPointerException::class)
//    fun handleNullPointerException(e: NullPointerException): BaseResponse {
//        return BaseResponse(
//            HttpStatus.BAD_REQUEST.value(),
//            code = "nullPointerException",
//            e.message,
//            null,
//        )
//    }

    @ExceptionHandler(AppException::class)
    fun handleAppException(ex: AppException): BaseResponse {
        return BaseResponse(
            status = HttpStatus.BAD_REQUEST.value(),
            message = ex.message ?: exceptionService.getMessage(ex),
            data = ex.data,
            code = exceptionService.getCode(ex)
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
