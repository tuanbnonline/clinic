package vn.vietlife.core.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.support.ResourceBundleMessageSource
import org.springframework.web.servlet.LocaleResolver
import org.springframework.web.servlet.i18n.CookieLocaleResolver
import java.util.*


@Configuration
class LocaleConfig {

    @Bean
    fun localeResolver(): LocaleResolver {
        return CookieLocaleResolver("LOCALE_COOKIE").apply {
            setDefaultLocale(Locale.Builder().setLanguage("vi").setRegion("VN").build())
        }

//        return AcceptHeaderLocaleResolver().apply {
//            setDefaultLocale(Locale.Builder().setLanguage("vi").setRegion("VN").build())
//        }
    }

    @Bean
    fun messageSource(): ResourceBundleMessageSource {
        return ResourceBundleMessageSource().apply {
            setBasename("i18n/messages")
            setDefaultEncoding("UTF-8")
        }
    }
}
