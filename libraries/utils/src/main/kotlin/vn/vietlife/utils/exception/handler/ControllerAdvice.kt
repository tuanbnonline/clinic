package vn.vietlife.utils.exception.handler

import jakarta.validation.ConstraintViolationException
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.annotation.AnnotatedElementUtils
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.dao.DataAccessException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.dao.EmptyResultDataAccessException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.client.HttpServerErrorException
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import vn.vietlife.utils.exception.AppException
import vn.vietlife.utils.exception.ResponseCode
import vn.vietlife.utils.exception.toErrorCode
import vn.vietlife.utils.payload.BaseResponse
import java.nio.file.AccessDeniedException

@RestControllerAdvice
class GlobalExceptionHandler(
    @Value("\${spring.application.name}")
    private val serviceName: String,
) {
    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    //1. AppException — các exception tự định nghĩa
    @ExceptionHandler(AppException::class)
    fun handleAppException(ex: AppException): ResponseEntity<BaseResponse<Any>> {
        val responseCode = ex.getResponseCode()
        // Hầu hết exception không override getResponseCode() nên rơi về UNDEFINED (500)
        // dù bản chất là 403/404/400 — QC-CRUD #3/#9: 64 endpoint trả 500 cho not-found.
        // Suy ra status đúng theo thứ tự: @ResponseStatus trên class exception
        // (ForbiddenException, NotFoundException...) rồi tới quy ước đặt tên/code notFound.
        val httpStatus = if (responseCode == ResponseCode.UNDEFINED) {
            AnnotatedElementUtils.findMergedAnnotation(ex.javaClass, ResponseStatus::class.java)?.code
                ?: if (ex.javaClass.simpleName.endsWith("NotFoundException") ||
                    ex.code.contains("notFound", ignoreCase = true)
                ) HttpStatus.NOT_FOUND else responseCode.httpStatus
        } else responseCode.httpStatus

        if (httpStatus.is5xxServerError) {
            logger.error("[$serviceName] AppException: ${ex.message}", ex)
        } else {
            logger.warn("[$serviceName] AppException (${httpStatus.value()}): ${ex.message}")
        }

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
    fun handleValidationException(ex: MethodArgumentNotValidException): ResponseEntity<BaseResponse<Any>> {
        logger.error("[$serviceName] Validation error: ${ex.message}", ex)
        val fieldErrors = ex.bindingResult.fieldErrors
            .groupBy(
                { it.field },
                { it.defaultMessage ?: "Giá trị không hợp lệ" }
            )
        val objectErrors = ex.bindingResult.globalErrors.associate {
            it.code to (it.defaultMessage ?: "Trạng thái đối tượng không hợp lệ")
        }

//        val errors = ex.bindingResult.allErrors.associate {
//            val fieldName = (it as ObjectError).code
//            val errorMessage = it.defaultMessage
//            fieldName to errorMessage
//        }

        val code = ResponseCode.UNDEFINED.toErrorCode()
        val message =
            fieldErrors.flatMap { it.value }.joinToString("\n") + "\n" + objectErrors.values.joinToString("\n")
        return ResponseEntity(
            BaseResponse(
                status = HttpStatus.PRECONDITION_FAILED.value(),
                code = code,
                message = message,
                data = mapOf(
                    "fieldErrors" to fieldErrors,
                    "objectErrors" to objectErrors
                )
            ),
            HttpStatus.PRECONDITION_FAILED
        )
    }

    //3. Validation lỗi từ @RequestParam, @PathVariable
    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolation(ex: ConstraintViolationException): ResponseEntity<BaseResponse<Any>> {
        logger.error("[$serviceName] Constraint violation: ${ex.message}", ex)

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
    fun handleMissingParams(ex: MissingServletRequestParameterException): ResponseEntity<BaseResponse<Any>> {
        logger.error("[$serviceName] Missing param: ${ex.parameterName}", ex)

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
    fun handleTypeMismatch(ex: MethodArgumentTypeMismatchException): ResponseEntity<BaseResponse<Any>> {
        logger.error("[$serviceName] Type mismatch: ${ex.name}", ex)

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
    fun handleInvalidJson(ex: HttpMessageNotReadableException): ResponseEntity<BaseResponse<Any>> {
        logger.error("[$serviceName] Invalid JSON", ex)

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
    fun handleAccessDenied(ex: AccessDeniedException): ResponseEntity<BaseResponse<Any>> {
        logger.error("[$serviceName] Access denied", ex)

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
    fun handleDataAccess(ex: DataAccessException): ResponseEntity<BaseResponse<Any>> {
        logger.error("[$serviceName] Data access error", ex)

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
    fun handleEmptyResult(ex: EmptyResultDataAccessException): ResponseEntity<BaseResponse<Any>> {
        logger.error("[$serviceName] Empty result", ex)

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
    fun handleDataIntegrity(ex: DataIntegrityViolationException): ResponseEntity<BaseResponse<Any>> {
        logger.error("[$serviceName] Data integrity violation", ex)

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
    fun handleRuntimeExceptions(ex: RuntimeException): ResponseEntity<BaseResponse<Any>> {
        logger.error("[$serviceName] Runtime exception", ex)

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
    fun handleServiceUnavailable(ex: HttpServerErrorException.ServiceUnavailable): ResponseEntity<BaseResponse<Any>> {
        logger.error("[$serviceName] Service unavailable", ex)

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
    fun handleGeneralException(ex: Exception): ResponseEntity<BaseResponse<Any>> {
        logger.error("[$serviceName] Unhandled exception", ex)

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
