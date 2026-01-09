package vn.vietlife.logservice.config

import org.apache.kafka.clients.consumer.ConsumerConfig
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory
import org.springframework.kafka.core.ConsumerFactory

@Configuration
class KafkaAuditLogConfig {

    @Bean
    fun auditLogListenerContainerFactory(
        consumerFactory: ConsumerFactory<String, Any>,
        props: AuditLogListenerProperties
    ): ConcurrentKafkaListenerContainerFactory<String, Any> {

        //Set batch size riêng cho topic audit-log
        val configProps = mapOf(ConsumerConfig.MAX_POLL_RECORDS_CONFIG to props.maxPollRecords)
        consumerFactory.updateConfigs(configProps) //chỉ an toàn nếu consumerFactory là DefaultKafkaConsumerFactory dùng riêng

        return ConcurrentKafkaListenerContainerFactory<String, Any>().apply {
            this.consumerFactory = consumerFactory     // gán consumer factory đã chỉnh sửa
            this.isBatchListener = true                // bật batch mode để listener nhận List<Any>
            this.setConcurrency(props.concurrency!!)  // số luồng parallel riêng cho audit-log
            this.containerProperties.pollTimeout = props.pollTimeout!! // poll timeout (ms)
        }
    }

    @Bean
    fun actionLogListenerContainerFactory(
        consumerFactory: ConsumerFactory<String, Any>,
        props: ActionLogListenerProperties
    ): ConcurrentKafkaListenerContainerFactory<String, Any> {

        //Set batch size riêng cho topic action-log
        val configProps = mapOf(ConsumerConfig.MAX_POLL_RECORDS_CONFIG to props.maxPollRecords)
        consumerFactory.updateConfigs(configProps) //chỉ an toàn nếu consumerFactory là DefaultKafkaConsumerFactory dùng riêng

        return ConcurrentKafkaListenerContainerFactory<String, Any>().apply {
            this.consumerFactory = consumerFactory     // gán consumer factory đã chỉnh sửa
            this.isBatchListener = true                // bật batch mode để listener nhận List<Any>
            this.setConcurrency(props.concurrency!!)  // số luồng parallel riêng cho action-log
            this.containerProperties.pollTimeout = props.pollTimeout!! // poll timeout (ms)
        }
    }
}

@ConfigurationProperties(prefix = "kafka.consumer.audit-log.listener")
class AuditLogListenerProperties {
    var maxPollRecords: Int? = null   // batch size
    var concurrency: Int? = null      // số thread
    var pollTimeout: Long? = null     // poll timeout ms
}

@ConfigurationProperties(prefix = "kafka.consumer.action-log.listener")
class ActionLogListenerProperties {
    var maxPollRecords: Int? = null   // batch size
    var concurrency: Int? = null      // số thread
    var pollTimeout: Long? = null     // poll timeout ms
}
