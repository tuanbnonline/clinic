package vn.vietlife.utils.i18n

import jakarta.servlet.http.HttpServletRequest
import org.springframework.context.support.ResourceBundleMessageSource
import org.springframework.stereotype.Component
import org.springframework.web.servlet.LocaleResolver

@Component
class I18n(
    private val localeResolver: LocaleResolver,
    private val messageSource: ResourceBundleMessageSource,
    private val request: HttpServletRequest,
) {

    fun getMessage(code: String, args: Array<Any>? = null): String {
        return messageSource.getMessage(code, args, localeResolver.resolveLocale(request))
    }
}
