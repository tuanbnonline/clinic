package vn.vietlife.sercurity

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import com.github.benmanes.caffeine.cache.Cache
import org.redisson.api.RTopic
import org.redisson.api.RedissonClient
import org.redisson.api.redisnode.RedisNodes
import org.redisson.redisnode.RedisNode
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component
import vn.vietlife.sercurity.dto.UserMenu
import vn.vietlife.sercurity.dto.VerifyActionParam
import java.time.Duration
import java.util.*


@Component
class CacheAsideSecurityService(
    val caffeineCache: Cache<String, Set<String>>,//L1
    val redissonClient: RedissonClient,//L2 Redis
    val cacheDistributedLockManager: CacheDistributedLockManager,
    val securityJDBCTemplate: SecurityJDBCTemplate,//DB
    val objectMapper: ObjectMapper,

    @param:Value("\${security.cacheL2.ttl}") val l2Ttl: Long,
) : DataSourceSecurityService, InitializingBean {
    val logger = LoggerFactory.getLogger(this::class.java)
    val SECURITY_CACHE_TOPIC = "security-cache-invalidate"
    val CACHE_L1_KEY_FORMAT = "user:%s%s" //caffeine  user:{userId}{menuId}
    val CACHE_L2_KEY_FORMAT = "user:%s" //Redis user:{userId}
    var _isCacheL2Alive = false

    val isCacheL2Alive: Boolean
        get() = _isCacheL2Alive


    @EventListener
    fun onCacheStatusChanged(event: CacheL2StatusChangedEvent) {
        _isCacheL2Alive = event.alive
    }


    override fun afterPropertiesSet() {
        //Check Status redis
        val redisNodes = redissonClient.getRedisNodes(RedisNodes.SINGLE)
        _isCacheL2Alive = try {
            redisNodes.instance.ping()
        } catch (e: Exception) {
            false
        }

        val topic: RTopic = redissonClient.getTopic(SECURITY_CACHE_TOPIC)
        topic.addListener(String::class.java) { channel, json ->
            val userMenus = objectMapper.readValue(
                json,
                object : TypeReference<List<UserMenu>>() {})
            val cacheL1Keys = userMenus.map { CACHE_L1_KEY_FORMAT.format(it.userId, it.menuId) }
            caffeineCache.invalidateAll(cacheL1Keys)

            val cacheL2Keys = userMenus.map { CACHE_L2_KEY_FORMAT.format(it.userId) }
            cacheL2Keys.forEach { cacheL2Key ->
                val rMap = redissonClient.getMap<UUID, Set<String>>(cacheL2Key)
                rMap.delete()
            }
            logger.info("Invalidated local cache for userIds: $userMenus")
        }
    }

    override fun verifyByMergeUserMenuAction(param: VerifyActionParam): Boolean {
        val dynamicActions = getDynamicAction(param)
        if (dynamicActions.isEmpty())
            return false//forbidden
        val staticActions = param.staticActions
        val isPermitted = if (param.strict) {
            //ACTION cau hinh match ACTION PERMISSION
            val actions = staticActions - dynamicActions
            actions.isEmpty()
        } else
        //  ACTION PERMISSION ton tai in ACTION cau hinh
            dynamicActions.containsAll(staticActions)
        return isPermitted
    }

    //Cache L1 size nho
    //Thoi gian song ngan
    //Tang hieu nang khi hot
    //Giup giam ap luc len bang thong & resource server Redis
    fun getCacheL1(param: VerifyActionParam): Set<String>? {
        //Check L1
        return caffeineCache.getIfPresent(
            CACHE_L1_KEY_FORMAT.format(param.userId, param.menuId)
        )
    }

    fun getCacheL2(param: VerifyActionParam): Set<String>? {
        //Check L2
        val rMap = redissonClient.getMap<UUID, Set<String>>(CACHE_L2_KEY_FORMAT.format(param.userId))
        return rMap.get(param.menuId)?.let {
            caffeineCache.put(CACHE_L1_KEY_FORMAT.format(param.userId, param.menuId), it)
            it
        }
    }


    fun getDynamicAction(param: VerifyActionParam): Set<String> {
        getCacheL1(param)?.let {
            return it
        }

        getCacheL2(param)?.let {
            return it
        }

        //Fetch DB
        //Ngan multithread fetch DB va update cache tren 1 key
        //Ngan multi-service fetch DB va update cache tren cung 1 key
        // tren cung 1 thoi diem
        return cacheDistributedLockManager
            .withLock(CACHE_L2_KEY_FORMAT.format(param.userId)) {
                //Khi Service A release lock Service B se goi vao -
                // get L1 - L2 de tranh Service B load DB va cap nhat Cache lai
                getCacheL1(param)?.let { return@withLock it }
                getCacheL2(param)?.let { return@withLock it }

                val actions = securityJDBCTemplate.findAllActions().associateBy { it.id }

            val dynamicActions = securityJDBCTemplate.mergeAllActionByMenuIdAndUserId(
                param.menuId, param.userId
            ).mapNotNull {
                    actions[it.actionId!!]?.code
                }.toSet()
                if (dynamicActions.isEmpty()) return@withLock dynamicActions

                caffeineCache.put(CACHE_L1_KEY_FORMAT.format(param.userId, param.menuId), dynamicActions)

                //Khi bạn gọi rMap.put(field, value) (hoặc fastPut) trên Redisson RMap / RMapCache:
                //Nếu Redis key (tên map) chưa tồn tại → Redis sẽ tạo key này.
                //Field và value bạn truyền sẽ được lưu dưới dạng field/value của hash.
                //Nghĩa là chỉ cần set 1 field, Redis tự động tạo key map nếu chưa có.
                val l2Key = CACHE_L2_KEY_FORMAT.format(param.userId)
                val rMap = redissonClient.getMap<UUID, Set<String>>(l2Key)
                val success = rMap.fastPut(param.menuId, dynamicActions)
                if (!success) {
                    logger.error("Can't fastPut Redis action menu: $l2Key")
                }
                //Set ttl l2
                rMap.expireAsync(
                    Duration.ofMinutes(l2Ttl)
                ).whenComplete { result, ex ->
                    if (ex == null) logger.info("TTL set key $l2Key successfully: $result")
                    else logger.error("Error setting TTL key $l2Key: ${ex.message}")
                }
                return@withLock dynamicActions
            }
    }


}
