package vn.vietlife.adminservice.config

import org.springframework.context.annotation.Configuration
import org.springframework.data.domain.PageRequest
import org.springframework.data.web.PageableHandlerMethodArgumentResolver
import org.springframework.web.method.support.HandlerMethodArgumentResolver
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer


@Configuration
class PageableConfiguration : WebMvcConfigurer {
    override fun addArgumentResolvers(argumentResolvers: MutableList<HandlerMethodArgumentResolver>) {
        val resolver = PageableHandlerMethodArgumentResolver()
        val unpagedHandle = UnpagedPageableResolver()

        resolver.setFallbackPageable(PageRequest.of(0, MAXIMUM_PAGE_SIZE))
        resolver.setMaxPageSize(MAXIMUM_PAGE_SIZE)

        argumentResolvers.addAll(listOf(resolver, unpagedHandle))
    }

    companion object {
        private const val MAXIMUM_PAGE_SIZE = Int.MAX_VALUE
    }
}