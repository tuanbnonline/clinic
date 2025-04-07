package vn.vietlife

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cloud.client.discovery.EnableDiscoveryClient

@SpringBootApplication
@EnableDiscoveryClient
class RegisterServiceApplication

fun main(args: Array<String>) {
    runApplication<RegisterServiceApplication>(*args)
}
