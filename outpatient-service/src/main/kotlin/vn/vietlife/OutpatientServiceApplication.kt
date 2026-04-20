package vn.vietlife

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.cloud.client.discovery.EnableDiscoveryClient
import org.springframework.cloud.openfeign.EnableFeignClients
import org.springframework.data.jpa.repository.config.EnableJpaAuditing
import org.springframework.data.web.config.EnableSpringDataWebSupport
import org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO
import org.springframework.scheduling.annotation.EnableAsync
import vn.vietlife.core.config.EnumSyncInitializer

@SpringBootApplication
@EnableDiscoveryClient
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
@EnableFeignClients(
    basePackages = ["vn.vietlife.utils.feign.common", "vn.vietlife.utils.feign.pacs"]
)
@EnableAsync
@ConfigurationPropertiesScan

class OutpatientServiceApplication

fun main(args: Array<String>) {
    runApplication<OutpatientServiceApplication>(*args) {
        addInitializers(EnumSyncInitializer())
    }
}
