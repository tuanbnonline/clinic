package vn.vietlife.mq.kafka

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.retrytopic.RetryTopicConfiguration
import org.springframework.kafka.retrytopic.RetryTopicConfigurationBuilder
import vn.vietlife.autoconfigure.condition.ConditionalExistsProperty

/**
 * Cấu hình Retry + DLT cho Kafka Listener
 *
 * Spring Kafka (>= 2.7) hỗ trợ cơ chế RetryTopic tự động:
 * - Khi consumer ném exception, message sẽ được gửi sang topic retry.
 * - Sau số lần retry (maxAttempts), message thất bại cuối cùng sẽ rơi vào DLT (Dead Letter Topic).
 * - DLT giúp lưu giữ hoặc xử lý riêng các message bị lỗi vĩnh viễn.
 */
@Configuration
@ConditionalExistsProperty(prefix = "spring.kafka", name = "retry")
class RetryKafkaConfig(
    private val retryProps: KafkaRetryProperties   // inject class @ConfigurationProperties đã được bind từ YAML
) {

    /**
     * Sinh ra danh sách RetryTopicConfiguration cho từng cấu hình topic.
     *
     * Ví dụ trong YAML:
     * spring:
     *   kafka:
     *     retry:
     *       configs:
     *         - topics: user-events
     *           backoff: 2000
     *           max-attempts: 3
     *           concurrency: 2
     *         - topics: order-events,payment-events
     *           backoff: 1000
     *           max-attempts: 5
     *           concurrency: 1
     *
     * → Mỗi phần tử trong configs tương ứng với 1 RetryTopicConfiguration được tạo.
     * Tạo danh sách cấu hình RetryTopic cho từng nhóm topic.
     * Mỗi cấu hình bao gồm cơ chế retry, backoff, concurrency và DLT.
     */
    @Bean
    fun retryTopicConfigurations(
        kafkaTemplate: KafkaTemplate<String, Any>
    ): List<RetryTopicConfiguration> {
        return retryProps.configs.map { cfg ->
            //Khởi tạo builder cho cấu hình retry của topic
            val builder = RetryTopicConfigurationBuilder.newInstance()
                // Thời gian chờ giữa các lần retry
                .fixedBackOff(cfg.backoff!!)
                //Số lần thử tối đa (bao gồm cả lần đầu tiên)
                .maxAttempts(cfg.maxAttempts!!)
                //Số consumer chạy song song khi xử lý retry topic
                .concurrency(cfg.concurrency!!)
                // Danh sách topic chính được áp dụng retry
                .includeTopics(cfg.topics!!.split(","))

            // Hậu tố cho Dead Letter Topic (DLT)
            //    → Khi message vượt quá số lần retry cho phép (maxAttempts),
            //      Spring Kafka sẽ tự động đẩy message đó sang topic DLT tương ứng.
            //    → Ví dụ: topic gốc = `user-events`, dltSuffix = `.DLT`
            //      → topic DLT = `user-events.DLT`
            //    → Các DLT topic này giúp ta tách riêng message lỗi ra để xử lý/thống kê sau.
            if (cfg.dltSuffix != null) builder.dltSuffix(cfg.dltSuffix)

            // Nếu được cấu hình cho phép auto-create, thì tạo topic retry/DLT nếu chưa tồn tại
            if (cfg.autoCreateTopics) {
                builder.autoCreateTopics(
                    true,               // bật auto-create
                    cfg.partitions,     // số partition (nếu có)
                    cfg.replication     // hệ số replication (nếu có)
                )
            }

            // Tạo đối tượng RetryTopicConfiguration hoàn chỉnh
            // (Spring Kafka sẽ tự đăng ký bean này và sinh ra các topic retry/DLT tương ứng)
            builder.create(kafkaTemplate)
        }
    }
}


/**
 * Lớp root đọc cấu hình từ:
 * spring.kafka.retry.*
 */
@ConfigurationProperties(prefix = "spring.kafka.retry")
class KafkaRetryProperties(
    var configs: List<KafkaRetryConfig> = emptyList()
)


/**
 * Cấu hình chi tiết cho từng nhóm topic retry/DLT trong Kafka.
 *
 * Mỗi phần tử trong `KafkaRetryProperties.configs` tương ứng với một nhóm topic
 * mà bạn muốn áp dụng cơ chế retry + dead-letter-topic (DLT).
 */
class KafkaRetryConfig {
    /**
     * Danh sách tên topic chính (cách nhau bằng dấu phẩy) áp dụng retry/DLT.
     *
     * Ví dụ: "order.created,order.updated"
     */
    var topics: String? = null

    /**
     * Thời gian chờ (millisecond) giữa các lần retry.
     *
     * Ví dụ: 5000 = 5 giây giữa mỗi lần thử lại.
     */
    var backoff: Long? = null

    /**
     * Tổng số lần xử lý lại (bao gồm cả lần đầu).
     *
     * Ví dụ: maxAttempts = 3 nghĩa là xử lý tối đa 3 lần (1 lần đầu + 2 lần retry).
     */
    var maxAttempts: Int? = null

    /**
     * Số luồng xử lý song song (concurrency) cho topic retry.
     *
     * Giúp tăng throughput của consumer group.
     */
    var concurrency: Int? = null

    /**
     * Hậu tố (suffix) của topic Dead Letter (DLT).
     *
     * Mặc định của Spring Kafka là `.DLT`, nhưng bạn có thể thay đổi để phù hợp convention.
     * Ví dụ: nếu dltSuffix = ".dead", thì topic `order.created` sẽ có DLT là `order.created.dead`.
     */
    var dltSuffix: String? = null

    /**
     * Cho phép tự động tạo các topic retry/DLT nếu chưa tồn tại.
     *
     * Mặc định = true để tránh lỗi khi topic chưa được tạo trước.
     */
    var autoCreateTopics: Boolean = true

    /**
     * Số lượng partitions khi tự động tạo topic.
     *
     * Nếu null → Kafka broker dùng giá trị mặc định.
     */
    var partitions: Int? = null

    /**
     * Hệ số replication cho topic (số bản sao trên cluster Kafka).
     *
     * Nếu null → Kafka broker dùng cấu hình mặc định.
     */
    var replication: Short? = null
}