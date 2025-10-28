import org.slf4j.LoggerFactory
import org.springframework.core.MethodParameter
import org.springframework.http.MediaType
import org.springframework.http.converter.HttpMessageConverter
import org.springframework.http.server.ServerHttpRequest
import org.springframework.http.server.ServerHttpResponse
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice
import vn.vietlife.utils.payload.BaseResponse
import java.time.LocalDateTime

@RestControllerAdvice
class BaseResponseWrapperAdvice : ResponseBodyAdvice<BaseResponse<Any>> {

    private val log = LoggerFactory.getLogger(BaseResponseWrapperAdvice::class.java)

    override fun supports(
        returnType: MethodParameter,
        converterType: Class<out HttpMessageConverter<*>>
    ): Boolean {
        return returnType.parameterType == BaseResponse::class.java
    }

    override fun beforeBodyWrite(
        body: BaseResponse<Any>?,
        returnType: MethodParameter,
        selectedContentType: MediaType,
        selectedConverterType: Class<out HttpMessageConverter<*>>,
        request: ServerHttpRequest,
        response: ServerHttpResponse
    ): BaseResponse<Any>? {
        if (body == null) return null

        log.info(
            "[WRAP] [{}] status={} code={} message={} at={}",
            request.uri.path,
            body.status,
            body.code,
            body.message,
            LocalDateTime.now()
        )

        return body
    }
}
