package vn.vietlife.utils.advice

import org.springframework.core.MethodParameter
import org.springframework.http.MediaType
import org.springframework.http.converter.HttpMessageConverter
import org.springframework.http.server.ServerHttpRequest
import org.springframework.http.server.ServerHttpResponse
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice
import vn.vietlife.utils.payload.BaseResponse

@RestControllerAdvice
class BaseResponseWrapperAdvice : ResponseBodyAdvice<BaseResponse> {


    override fun supports(returnType: MethodParameter, converterType: Class<out HttpMessageConverter<*>>): Boolean {
        return returnType.parameterType == BaseResponse::class.java
    }

    //TODO: ghi log
    override fun beforeBodyWrite(
        body: BaseResponse?,
        returnType: MethodParameter,
        selectedContentType: MediaType,
        selectedConverterType: Class<out HttpMessageConverter<*>>,
        request: ServerHttpRequest,
        response: ServerHttpResponse
    ): BaseResponse? {
        return body
    }
}