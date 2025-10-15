package vn.vietlife.sercurity

import com.github.benmanes.caffeine.cache.Cache
import com.github.benmanes.caffeine.cache.Caffeine
import org.redisson.Redisson
import org.redisson.api.RedissonClient
import org.redisson.config.Config
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.io.Resource
import java.io.IOException
import java.util.concurrent.TimeUnit


@Configuration
class SecurityCacheConfig(
//    val redisConnectionFactory: RedisConnectionFactory,
//    val redisProperties: RedisProperties,
) {

    @Bean(destroyMethod = "shutdown")
    @Throws(IOException::class)
    fun redisson(@Value("classpath:/redisson.yaml") configFile: Resource): RedissonClient {
        val config: Config = Config.fromYAML(configFile.inputStream)
        return Redisson.create(config)
    }
//    @Bean
//    fun redisTemplate(): RedisTemplate<String?, Any?> {
//        val redisTemplate = RedisTemplate<String?, Any?>()
//        redisTemplate.keySerializer = StringRedisSerializer()
//        redisTemplate.hashKeySerializer = GenericToStringSerializer(Any::class.java)
//        redisTemplate.hashValueSerializer = JdkSerializationRedisSerializer()
//        redisTemplate.valueSerializer = JdkSerializationRedisSerializer()
//        redisTemplate.connectionFactory = redisConnectionFactory
//        return redisTemplate
//    }

    @Bean
    fun securityCacheL1(): Cache<String, Set<String>> {
        return Caffeine.newBuilder()
            .maximumSize(10_000) // khi đủ 10_000 key -> tự động loại bỏ key ít truy cập
            .expireAfterAccess(5, TimeUnit.MINUTES) // xóa nếu 5 phút không được truy cập
//            .recordStats() // bật thống kê cache hit/miss
            .build();
    }
}