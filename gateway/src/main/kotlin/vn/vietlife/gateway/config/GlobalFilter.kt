package vn.vietlife.gateway.config

import org.springframework.cloud.gateway.filter.GatewayFilterChain
import org.springframework.cloud.gateway.filter.GlobalFilter
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import reactor.core.publisher.Mono


@Component
@Order(-1)
class CustomGlobalFilter : GlobalFilter {
    override fun filter(exchange: ServerWebExchange?, chain: GatewayFilterChain): Mono<Void> {
        println("global")
        return chain.filter(exchange)
    }
}