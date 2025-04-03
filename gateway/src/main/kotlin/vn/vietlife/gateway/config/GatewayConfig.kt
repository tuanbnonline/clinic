package vn.vietlife.gateway.config

import org.springframework.cloud.gateway.route.RouteLocator
import org.springframework.cloud.gateway.route.builder.PredicateSpec
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration


@Configuration
class GatewayConfig {

    @Bean
    fun customRouteLocator(builder: RouteLocatorBuilder): RouteLocator {
        return builder.routes()
            .route(
                "admin-service"
            ) { r: PredicateSpec ->
                r.path("/admin-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("http://localhost:8082")
            }
            //TODO: Add more service
            .route(
                "product-service"
            ) { r: PredicateSpec ->
                r.path("/product-service/**")
                    .filters { f -> f.stripPrefix(1) }
                    .uri("http://localhost:8082")
            }
            .build()
    }
}