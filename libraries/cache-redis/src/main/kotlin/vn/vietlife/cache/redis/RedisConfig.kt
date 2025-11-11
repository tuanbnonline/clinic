package vn.vietlife.cache.redis

import org.redisson.Redisson
import org.redisson.api.RedissonClient
import org.redisson.config.Config
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.PropertySource
import org.springframework.core.io.Resource
import vn.vietlife.utils.autoconfigure.condition.ConditionalExistsProperty
import java.io.IOException

@Configuration
//@ConditionalExistsProperty(prefix = "spring.data", name = "redis")
@PropertySource("classpath:redis.properties")
class RedisConfig(
    @Value("\${spring.data.redis.url}")
    private val redisUrl: String,
    @Value("\${spring.data.redis.password}")
    private val redisPassword: String,
) {

    @Bean(destroyMethod = "shutdown")
    @Throws(IOException::class)
    fun redisson(@Value("classpath:/redisson.yaml") configFile: Resource): RedissonClient {
        val config: Config = Config.fromYAML(configFile.inputStream)
        config.useSingleServer().address = redisUrl
        config.useSingleServer().password = redisPassword
        config.setLazyInitialization(true)
//        config.connectionListener = object : ConnectionListener {
//            override fun onConnect(addr: InetSocketAddress?) {
//            }
//
//            override fun onDisconnect(addr: InetSocketAddress?) {
//            }
//
//        }
        return Redisson.create(config)
    }
}