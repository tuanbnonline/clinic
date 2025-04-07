package vn.vietlife.core.config

import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.context.support.ResourceBundleMessageSource
import org.springframework.stereotype.Component

@Component
class I18n(
    private val messageSource: ResourceBundleMessageSource,
) {
    fun getMessage(code: String, args: Array<Any>? = null): String {
        val locale = LocaleContextHolder.getLocale()
        return messageSource.getMessage(code, args, locale)
    }
}
