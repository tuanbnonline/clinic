package vn.vietlife.mobileapiservice

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan

class MobileApiServiceApplication

fun main(args: Array<String>) {
    runApplication<MobileApiServiceApplication>(*args)
}
