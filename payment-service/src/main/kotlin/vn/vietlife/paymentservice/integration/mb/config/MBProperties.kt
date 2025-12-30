package vn.vietlife.paymentservice.integration.mb.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "integration.mb")
class MBProperties {
    lateinit var endpoint: String
    lateinit var username: String
    lateinit var secretKey: String

    lateinit var token: Token

    class Token {
        lateinit var username: String
        lateinit var password: String
    }
}