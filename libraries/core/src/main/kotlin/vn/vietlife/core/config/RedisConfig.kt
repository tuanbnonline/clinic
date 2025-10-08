package vn.vietlife.core.config

import org.springframework.boot.autoconfigure.data.redis.RedisProperties
import org.springframework.cache.annotation.CachingConfigurer
import org.springframework.cache.annotation.EnableCaching
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.data.redis.serializer.GenericToStringSerializer
import org.springframework.data.redis.serializer.JdkSerializationRedisSerializer
import org.springframework.data.redis.serializer.StringRedisSerializer


@Configuration
@EnableCaching
class RedisConfig(
    val redisConnectionFactory: RedisConnectionFactory,
    val redisProperties: RedisProperties,
) : CachingConfigurer {

    @Bean
    fun redisTemplate(): RedisTemplate<String?, Any?> {
        val redisTemplate = RedisTemplate<String?, Any?>()
        redisTemplate.keySerializer = StringRedisSerializer()
//        redisTemplate.hashKeySerializer = GenericToStringSerializer(Any::class.java)
        redisTemplate.hashValueSerializer = JdkSerializationRedisSerializer()
        redisTemplate.valueSerializer = JdkSerializationRedisSerializer()
        redisTemplate.connectionFactory = redisConnectionFactory
        return redisTemplate
    }
}