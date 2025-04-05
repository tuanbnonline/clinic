package vn.vietlife.minio.config

import io.minio.MinioClient
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class MinioConfig() {
    //    @Value("\${minio.endpoint}")
    private val endpoint: String? = "http://localhost:9000"

    //    @Value("\${minio.access-key}")
    private val accessKey: String? = "minioadmin"

    //    @Value("\${minio.secret-key}")
    private val secretKey: String? = "minioadmin"

    @Bean
    fun minioClient(): MinioClient {
        return MinioClient.builder()
            .endpoint(endpoint)
            .credentials(accessKey, secretKey)
            .build()
    }
}