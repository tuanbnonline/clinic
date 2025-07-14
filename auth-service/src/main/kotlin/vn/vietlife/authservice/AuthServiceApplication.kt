package vn.vietlife.authservice

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.data.jpa.repository.config.EnableJpaAuditing

@SpringBootApplication(scanBasePackages = ["vn.vietlife.authservice", "vn.vietlife.core"])
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
class AuthServiceApplication

fun main(args: Array<String>) {
    runApplication<AuthServiceApplication>(*args)
}
