//package vn.vietlife.outpatientservice.business.config
//
//import dev.nicklasw.squiggly.filter.SquigglyPropertyFilter
//import dev.nicklasw.squiggly.web.RequestSquigglyContextProvider
//import org.springframework.boot.web.servlet.FilterRegistrationBean
//import org.springframework.context.annotation.Bean
//
//
//class Squiggly {
//    @Bean
//    fun squigglyRequestFilter(): FilterRegistrationBean<*> {
//        val filter: FilterRegistrationBean<*> = FilterRegistrationBean<Any?>()
//        filter.setFilter(SquigglyPropertyFilter(RequestSquigglyContextProvider()))
//        filter.setOrder(1)
//        return filter
//    }
//
//}