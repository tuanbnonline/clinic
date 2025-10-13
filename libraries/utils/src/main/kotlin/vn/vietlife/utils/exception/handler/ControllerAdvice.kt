package vn.vietlife.utils.exception

import jakarta.validation.ConstraintViolationException
import org.springframework.beans.factory.annotation.Value
import org.springframework.dao.DataAccessException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.dao.EmptyResultDataAccessException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.client.HttpServerErrorException
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import vn.vietlife.utils.payload.BaseResponse

@RestControllerAdvice
class GlobalExceptionHandler(
    @Value("\${spring.application.name}")
    private val serviceName: String
) {

    //1. AppException — các exception tự định nghĩa
    @ExceptionHandler(AppException::class)
    fun handleAppException(ex: AppException): ResponseEntity<BaseResponse> {
        val responseCode = ex.getResponseCode()
        val httpStatus = responseCode.httpStatus

        return ResponseEntity(
            BaseResponse(
                status = httpStatus.value(),
                code = responseCode.toErrorCode(),
                message = ex.message,
                data = ex.data
            ),
            httpStatus
        )
    }

    //2. Validation lỗi @Valid trong @RequestBody
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationException(ex: MethodArgumentNotValidException): ResponseEntity<BaseResponse> {
        val errors = ex.bindingResult.allErrors.associate {
            val fieldName = (it as FieldError).field
            val errorMessage = it.defaultMessage
            fieldName to errorMessage
        }

        val code = ResponseCode.UNDEFINED.toErrorCode()
        return ResponseEntity(
            BaseResponse(
                status = HttpStatus.BAD_REQUEST.value(),
                code = code,
                message = "Dữ liệu không hợp lệ.",
                data = errors
            ),
            HttpStatus.BAD_REQUEST
        )
    }

    //3. Validation lỗi từ @RequestParam, @PathVariable
    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolation(ex: ConstraintViolationException): ResponseEntity<BaseResponse> {
        val errors = ex.constraintViolations.associate {
            it.propertyPath.toString() to it.message
        }

        val code = ResponseCode.UNDEFINED.toErrorCode()
        return ResponseEntity(
            BaseResponse(
                status = HttpStatus.BAD_REQUEST.value(),
                code = code,
                message = "Dữ liệu không hợp lệ.",
                data = errors
            ),
            HttpStatus.BAD_REQUEST
        )
    }

    //4. Thiếu tham số request
    @ExceptionHandler(MissingServletRequestParameterException::class)
    fun handleMissingParams(ex: MissingServletRequestParameterException): ResponseEntity<BaseResponse> {
        val code = ResponseCode.UNDEFINED.toErrorCode()
        return ResponseEntity(
            BaseResponse(
                status = HttpStatus.BAD_REQUEST.value(),
                code = code,
                message = "Thiếu tham số '${ex.parameterName}'."
            ),
            HttpStatus.BAD_REQUEST
        )
    }

    //5. Kiểu dữ liệu sai (ví dụ param = text nhưng yêu cầu Int)
    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleTypeMismatch(ex: MethodArgumentTypeMismatchException): ResponseEntity<BaseResponse> {
        val code = ResponseCode.UNDEFINED.toErrorCode()
        return ResponseEntity(
            BaseResponse(
                status = HttpStatus.BAD_REQUEST.value(),
                code = code,
                message = "Sai kiểu dữ liệu cho tham số '${ex.name}'."
            ),
            HttpStatus.BAD_REQUEST
        )
    }

    //6. JSON mapping lỗi
    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleInvalidJson(ex: HttpMessageNotReadableException): ResponseEntity<BaseResponse> {
        val code = ResponseCode.UNDEFINED.toErrorCode()
        return ResponseEntity(
            BaseResponse(
                status = HttpStatus.BAD_REQUEST.value(),
                code = code,
                message = "Dữ liệu JSON không hợp lệ hoặc sai định dạng."
            ),
            HttpStatus.BAD_REQUEST
        )
    }

    //7. Bị chặn quyền (Spring Security)
    @ExceptionHandler(AccessDeniedException::class)
    fun handleAccessDenied(ex: AccessDeniedException): ResponseEntity<BaseResponse> {
        val responseCode = ResponseCode.AUTH_FORBIDDEN
        return ResponseEntity(
            BaseResponse(
                status = responseCode.httpStatus.value(),
                code = responseCode.toErrorCode(),
                message = "Bạn không có quyền thực hiện hành động này."
            ),
            responseCode.httpStatus
        )
    }

    //8. Repository / JPA lỗi chung
    @ExceptionHandler(DataAccessException::class)
    fun handleDataAccess(ex: DataAccessException): ResponseEntity<BaseResponse> {
        val responseCode = ResponseCode.UNDEFINED
        val httpStatus = responseCode.httpStatus
        return ResponseEntity(
            BaseResponse(
                status = httpStatus.value(),
                code = responseCode.toErrorCode(),
                message = "Lỗi truy vấn dữ liệu: ${ex.rootCause?.message ?: ex.message}"
            ),
            httpStatus
        )
    }

    //9. Không tìm thấy dữ liệu khi xóa, findById...
    @ExceptionHandler(EmptyResultDataAccessException::class)
    fun handleEmptyResult(ex: EmptyResultDataAccessException): ResponseEntity<BaseResponse> {
        val responseCode = ResponseCode.UNDEFINED
        return ResponseEntity(
            BaseResponse(
                status = HttpStatus.NOT_FOUND.value(),
                code = responseCode.toErrorCode(),
                message = "Không tìm thấy dữ liệu: ${ex.message}"
            ),
            HttpStatus.NOT_FOUND
        )
    }

    //10. Vi phạm ràng buộc DB (unique, foreign key,…)
    @ExceptionHandler(DataIntegrityViolationException::class)
    fun handleDataIntegrity(ex: DataIntegrityViolationException): ResponseEntity<BaseResponse> {
        val responseCode = ResponseCode.UNDEFINED
        val httpStatus = HttpStatus.BAD_REQUEST
        return ResponseEntity(
            BaseResponse(
                status = httpStatus.value(),
                code = responseCode.toErrorCode(),
                message = "Dữ liệu vi phạm ràng buộc hoặc trùng lặp. ${ex.rootCause?.message}"
            ),
            httpStatus
        )
    }

    //11. NullPointer / IllegalState / IllegalArgument / Runtime
    @ExceptionHandler(
        NullPointerException::class,
        IllegalStateException::class,
        IllegalArgumentException::class
    )
    fun handleRuntimeExceptions(ex: RuntimeException): ResponseEntity<BaseResponse> {
        val responseCode = ResponseCode.UNDEFINED
        val httpStatus = HttpStatus.INTERNAL_SERVER_ERROR
        return ResponseEntity(
            BaseResponse(
                status = httpStatus.value(),
                code = responseCode.toErrorCode(),
                message = "Lỗi xử lý hệ thống: ${ex.message}"
            ),
            httpStatus
        )
    }

    //12. Lỗi service khác trả về 5xx
    @ExceptionHandler(HttpServerErrorException.ServiceUnavailable::class)
    fun handleServiceUnavailable(ex: HttpServerErrorException.ServiceUnavailable): ResponseEntity<BaseResponse> {
        val responseCode = ResponseCode.UNDEFINED
        val httpStatus = responseCode.httpStatus
        return ResponseEntity(
            BaseResponse(
                code = responseCode.toErrorCode(),
                status = httpStatus.value(),
                message = "Dịch vụ tạm thời không khả dụng. Vui lòng thử lại sau."
            ), httpStatus
        )
    }

    //13. Cuối cùng — fallback cho mọi lỗi khác
    @ExceptionHandler(Exception::class)
    fun handleGeneralException(ex: Exception): ResponseEntity<BaseResponse> {
        val responseCode = ResponseCode.UNDEFINED
        val httpStatus = responseCode.httpStatus
        return ResponseEntity(
            BaseResponse(
                status = httpStatus.value(),
                code = responseCode.toErrorCode(),
                message = ex.message ?: "Lỗi không xác định"
            ),
            httpStatus
        )
    }
}
