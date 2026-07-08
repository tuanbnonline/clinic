package vn.vietlife

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.cloud.client.discovery.EnableDiscoveryClient
import org.springframework.cloud.openfeign.EnableFeignClients
import org.springframework.data.jpa.repository.config.EnableJpaAuditing
import org.springframework.data.web.config.EnableSpringDataWebSupport
import org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode
import org.springframework.kafka.annotation.EnableKafka
import org.springframework.scheduling.annotation.EnableAsync
import vn.vietlife.core.config.EnumSyncInitializer

// Platform service — hợp nhất auth + abac + file + log (P1 kế hoạch hợp nhất kiến trúc).
// Cả 4 module cũ nằm chung package gốc vn.vietlife nên component scan mặc định bao trọn;
// các REST path giữ nguyên (auth, abac, file, action-log) — gateway trỏ 4 prefix cũ về app này.
@SpringBootApplication
@EnableDiscoveryClient
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
@EnableSpringDataWebSupport(pageSerializationMode = PageSerializationMode.VIA_DTO)
@EnableFeignClients
@ConfigurationPropertiesScan
@EnableKafka
@EnableAsync
class PlatformServiceApplication

fun main(args: Array<String>) {
    runApplication<PlatformServiceApplication>(*args) {
        addInitializers(EnumSyncInitializer())
    }
}
