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
import org.springframework.scheduling.annotation.EnableScheduling
import vn.vietlife.core.config.EnumSyncInitializer

// his-core — hợp nhất outpatient + payment (P2 kế hoạch hợp nhất kiến trúc).
// REST path giữ nguyên; gateway trỏ 2 prefix cũ về app này. Giao tiếp payment↔outpatient
// đi qua api-internal (cùng transaction), không còn Feign nội bộ giữa 2 module.
@SpringBootApplication
@EnableDiscoveryClient
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
@EnableFeignClients(
    basePackages = [
        "vn.vietlife.utils.feign.common",
        "vn.vietlife.utils.feign.pacs",
        "vn.vietlife.utils.feign.invoice",
        "vn.vietlife.paymentservice.config",
        "vn.vietlife.paymentservice.integration",
        "vn.vietlife.integration.pacs.client",   // P3: PACS client của paraclinical
    ]
)
@EnableAsync
@EnableScheduling   // P3: cron của admin (reset seq, stock pres, abac sync — có ShedLock)
@ConfigurationPropertiesScan
class HisCoreApplication

fun main(args: Array<String>) {
    runApplication<HisCoreApplication>(*args) {
        addInitializers(EnumSyncInitializer())
    }
}
