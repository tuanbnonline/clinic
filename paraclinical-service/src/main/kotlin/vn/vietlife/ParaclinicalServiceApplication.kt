package vn.vietlife

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.cloud.client.discovery.EnableDiscoveryClient
import org.springframework.cloud.openfeign.EnableFeignClients
import org.springframework.data.jpa.repository.config.EnableJpaAuditing
import org.springframework.data.web.config.EnableSpringDataWebSupport
import vn.vietlife.core.config.EnumSyncInitializer

@SpringBootApplication
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
@EnableDiscoveryClient
@EnableFeignClients(
    basePackages = ["vn.vietlife.utils.feign.common", "vn.vietlife.integration.pacs.client"]
)
@ConfigurationPropertiesScan

class ParaclinicalServiceApplication

fun main(args: Array<String>) {
    runApplication<ParaclinicalServiceApplication>(*args) {
        addInitializers(EnumSyncInitializer())
    }
}
