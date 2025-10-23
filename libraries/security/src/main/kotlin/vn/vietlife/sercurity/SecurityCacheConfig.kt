package vn.vietlife.sercurity

import com.github.benmanes.caffeine.cache.Cache
import com.github.benmanes.caffeine.cache.Caffeine
import org.redisson.Redisson
import org.redisson.api.RedissonClient
import org.redisson.config.Config
import org.redisson.connection.ConnectionListener
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.PropertySource
import org.springframework.core.io.Resource
import java.io.IOException
import java.net.InetSocketAddress
import java.util.concurrent.TimeUnit


@Configuration
@PropertySource("classpath:security.properties")
class SecurityCacheConfig(
    @Value("\${security.cacheL1.maximumSize}")
    private val l1MaximumSize: Long,
    @Value("\${security.cacheL1.ttl}")
    private val l1Ttl: Long,
    @Value("\${spring.data.redis.url}")
    private val url: String,
    @Value("\${spring.data.redis.password}")
    private val password: String,
) {


    @Bean(destroyMethod = "shutdown")
    @Throws(IOException::class)
    fun redisson(@Value("classpath:/redisson.yaml") configFile: Resource): RedissonClient {
        val config: Config = Config.fromYAML(configFile.inputStream)
        config.useSingleServer().address = url
        config.useSingleServer().password = password
        config.setLazyInitialization(true)
        config.connectionListener = object : ConnectionListener {
            override fun onConnect(addr: InetSocketAddress?) {
            }

            override fun onDisconnect(addr: InetSocketAddress?) {
            }

        }
        return Redisson.create(config)
    }

    @Bean
    fun securityCacheL1(): Cache<String, Set<String>> {
        return Caffeine.newBuilder()
            .maximumSize(l1MaximumSize) // khi đủ l1MaximumSize key -> tự động loại bỏ key ít truy cập
            .expireAfterAccess(l1Ttl, TimeUnit.MINUTES) // xóa nếu l1Ttl phút không được truy cập
//            .recordStats() // bật thống kê cache hit/miss
            .build();
    }
}