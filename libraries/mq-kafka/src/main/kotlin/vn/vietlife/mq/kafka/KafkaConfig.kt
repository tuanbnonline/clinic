package vn.vietlife.mq.kafka

import org.springframework.boot.autoconfigure.kafka.KafkaProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.core.DefaultKafkaProducerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.core.ProducerFactory


@Configuration
class KafkaConfig {

    @Bean
    fun producerFactory(kafkaProperties: KafkaProperties): ProducerFactory<String, Any> {
        val props = kafkaProperties.buildProducerProperties().toMutableMap()
        
        // Non-blocking producer configuration để không block luồng chính
        // max.block.ms: Thời gian tối đa block khi gửi message (100ms - rất ngắn)
        props["max.block.ms"] = "100"
        
        // buffer.memory: Memory buffer cho producer (32MB)
        props["buffer.memory"] = "33554432"
        
        // acks: 1 = chỉ cần leader acknowledge (nhanh hơn all, an toàn hơn 0)
        props["acks"] = "1"
        
        // linger.ms: Thời gian đợi để batch messages (5ms - cân bằng giữa latency và throughput)
        props["linger.ms"] = "5"
        
        // batch.size: Kích thước batch (16KB)
        props["batch.size"] = "16384"
        
        // compression.type: Nén message để giảm network traffic
        props["compression.type"] = "snappy"
        
        // retries: Số lần retry khi gửi thất bại
        props["retries"] = "3"
        
        // request.timeout.ms: Timeout cho request
        props["request.timeout.ms"] = "30000"
        
        // delivery.timeout.ms: Timeout cho delivery
        props["delivery.timeout.ms"] = "120000"
        
        return DefaultKafkaProducerFactory(props)
    }

    @Bean
    fun kafkaTemplate(producerFactory: ProducerFactory<String, Any>): KafkaTemplate<String, Any> {
        return KafkaTemplate(producerFactory)
    }
}