package vn.vietlife.utils.mq

import org.springframework.boot.autoconfigure.kafka.KafkaProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.PropertySource
import org.springframework.kafka.annotation.EnableKafka

@EnableKafka
@Configuration
@PropertySource("classpath:kafka.yml")
@EnableConfigurationProperties(KafkaProperties::class)
class KafkaConfig {
}