package vn.vld

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication(scanBasePackages = ["vn.vld"])
class LisApplication

fun main(args: Array<String>) {
    runApplication<LisApplication>(*args)
}
