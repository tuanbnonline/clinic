package vn.vietlife.sercurity

import org.redisson.api.NodeType
import org.redisson.api.RedissonClient
import org.redisson.api.redisnode.RedisNodes
import org.redisson.connection.ConnectionListener
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.InitializingBean
import org.springframework.context.ApplicationEventPublisher
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.net.InetSocketAddress

@Component
class RedisHealthWatcher(
    private val redissonClient: RedissonClient,
    private val eventPublisher: ApplicationEventPublisher
) : ConnectionListener, InitializingBean {
    private val log = LoggerFactory.getLogger(javaClass)
    private var lastAlive = true

    override fun afterPropertiesSet() {
        //Lắng nghe sự kiện connect/disconnect trực tiếp từ Redisson
//        tai sao ping rồi con handle sự kiện
//        Vì sao chỉ dùng 1 trong 2 là không đủ
//         Nếu chỉ rely vào sự kiện:
//        Ví dụ:
//        Mạng lag 1 giây → socket drop → onDisconnect() bắn.
//        Redis vẫn sống → bạn báo nhầm là Redis down.
//        Sau 1 giây, Redis tự reconnect → không có event “reconnect” chính thức → bạn không biết Redis hồi sinh.
//        Kết quả: bạn có false alarm và thiếu tín hiệu hồi phục.
        redissonClient.config.connectionListener = this
    }

    //Ping định kỳ để xác thực trạng thái thật sự (phòng false event)
    //Sự kiện onDisconnect(node) trong Redisson chỉ báo:
    //“Kết nối TCP giữa Redisson và Redis node này vừa bị mất.”
    //Tức là chỉ biết socket bị ngắt, chưa biết Redis thật sự down hay không.
    //Nếu bạn dựa 100% vào onDisconnect() → dễ false positive (tưởng Redis chết nhưng thật ra chỉ lag nhẹ).
    @Scheduled(fixedDelay = 10_000)
    fun verifyRedisConnection() {
        try {
            val redisNodes = redissonClient.getRedisNodes(RedisNodes.SINGLE)
            redisNodes.pingAll()
            if (!lastAlive) {
                log.info("Redis reconnected via ping check")
                eventPublisher.publishEvent(CacheL2StatusChangedEvent(true))
                lastAlive = true
            }
        } catch (ex: Exception) {
            if (lastAlive) {
                log.error("⚠Redis unreachable (ping failed): ${ex.message}")
                eventPublisher.publishEvent(CacheL2StatusChangedEvent(false))
                lastAlive = false
            }
        }
    }

    override fun onConnect(addr: InetSocketAddress?) {}

    override fun onDisconnect(addr: InetSocketAddress?) {}

    override fun onConnect(addr: InetSocketAddress?, nodeType: NodeType?) {
        log.info("Redis connected: ${addr?.address}")
        if (!lastAlive) {
            eventPublisher.publishEvent(CacheL2StatusChangedEvent(true))
            lastAlive = true
        }
    }

    override fun onDisconnect(addr: InetSocketAddress?, nodeType: NodeType?) {
        log.warn("Redis disconnected: ${addr?.address}")
        if (lastAlive) {
            eventPublisher.publishEvent(CacheL2StatusChangedEvent(false))
            lastAlive = false
        }
    }


}

class CacheL2StatusChangedEvent(val alive: Boolean)