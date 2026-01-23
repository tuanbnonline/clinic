package vn.vietlife.utils.feign.config

import feign.RequestInterceptor
import feign.auth.BasicAuthRequestInterceptor
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean

class FeignPacsConfig(

    @Value("\${pacs.ris.username}")
    private val userNamePacs: String?,
    @Value("\${pacs.ris.password}")
    private val passwordPacs: String?,
) {

    @Bean
    fun basicAuthRequestInterceptor(): RequestInterceptor {
        return BasicAuthRequestInterceptor(userNamePacs, passwordPacs)
    }
}