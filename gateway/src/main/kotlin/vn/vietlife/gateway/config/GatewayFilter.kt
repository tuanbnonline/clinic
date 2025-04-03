package vn.vietlife.gateway.config


//@Component
//class CustomGatewayFilter : AbstractGatewayFilterFactory<CustomGatewayFilter.Config>(Config::class.java) {
//    class Config{
//
//    }
//
//    override fun apply(config: Config): GatewayFilter {
//        return GatewayFilter { exchange: ServerWebExchange?, chain: GatewayFilterChain ->
//            println("Gateway Filter - Processing request for a specific route")
//            chain.filter(exchange)
//        }
//    }
//}