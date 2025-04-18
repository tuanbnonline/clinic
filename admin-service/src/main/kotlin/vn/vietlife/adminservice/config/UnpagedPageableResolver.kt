package vn.vietlife.adminservice.config

import jakarta.servlet.http.HttpServletRequest
import org.springframework.core.MethodParameter
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableHandlerMethodArgumentResolver
import org.springframework.web.bind.support.WebDataBinderFactory
import org.springframework.web.context.request.NativeWebRequest
import org.springframework.web.method.support.ModelAndViewContainer

class UnpagedPageableResolver : PageableHandlerMethodArgumentResolver() {

    override fun resolveArgument(
        methodParameter: MethodParameter,
        mavContainer: ModelAndViewContainer?,
        webRequest: NativeWebRequest,
        binderFactory: WebDataBinderFactory?
    ): Pageable {
        val request = webRequest.getNativeRequest(HttpServletRequest::class.java)

        val hasPage = request?.getParameter("page") != null
        val hasSize = request?.getParameter("size") != null
        val hasSort = request?.getParameter("sort") != null

        return if (hasPage || hasSize || hasSort) {
            super.resolveArgument(methodParameter, mavContainer, webRequest, binderFactory)
        } else {
            Pageable.unpaged()
        }
    }
}
