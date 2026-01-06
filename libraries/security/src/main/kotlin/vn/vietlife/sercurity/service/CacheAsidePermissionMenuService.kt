package vn.vietlife.sercurity.service

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import com.github.benmanes.caffeine.cache.Cache
import org.redisson.api.RTopic
import org.redisson.api.RedissonClient
import org.redisson.api.redisnode.RedisNodes
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component
import vn.vietlife.sercurity.*
import java.time.Duration


@Component
class CacheAsidePermissionMenuService(
    val caffeineCache: Cache<String, Set<String>>,//L1
    val redissonClient: RedissonClient,//L2 Redis
    val cacheDistributedLockManager: CacheDistributedLockManager,
    val securityJDBCClient: SecurityJDBCClient,//DB
    val objectMapper: ObjectMapper,

    @param:Value("\${security.cacheL2.ttl}") val l2Ttl: Long,
) : DataSourceSecurityService, InitializingBean {
    val logger = LoggerFactory.getLogger(this::class.java)
    val PERMISSION_MENU_CACHE_INVALIDATE_TOPIC = "permission-menu-cache-invalidate"
    val CACHE_L1_KEY_FORMAT = "perm:%s:%s:%s" // caffeine perm:{userId}:{siteId}:{menuId}
    val CACHE_L2_KEY_FORMAT = "perm:%s" // Redis Hash key perm:{userId}
    val CACHE_L2_FIELD_FORMAT = "%s:%s" // field {siteId}:{menuId}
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

        val topic: RTopic = redissonClient.getTopic(PERMISSION_MENU_CACHE_INVALIDATE_TOPIC)
        topic.addListener(String::class.java) { channel, json ->
            val userMenus = objectMapper.readValue(
                json,
                object : TypeReference<List<UserMenu>>() {})

            // Invalidate L1 keys (site-aware). If siteId missing (older publisher), invalidate all L1 keys for that userId.
            val l1KeysExact = userMenus
                .filter { it.siteId != null }
                .map { CACHE_L1_KEY_FORMAT.format(it.userId, it.siteId, it.menuId) }
            if (l1KeysExact.isNotEmpty()) {
                caffeineCache.invalidateAll(l1KeysExact)
            }

            val legacyUserIds = userMenus.filter { it.siteId == null }.map { it.userId }.toSet()
            if (legacyUserIds.isNotEmpty()) {
                val keysToInvalidate = caffeineCache.asMap().keys.filter { key ->
                    legacyUserIds.any { uid -> key.startsWith("perm:$uid:") }
                }
                caffeineCache.invalidateAll(keysToInvalidate)
            }

            // Invalidate L2 (per user). We keep a single hash per user, so delete the entire hash for safety.
            val cacheL2Keys = userMenus.map { CACHE_L2_KEY_FORMAT.format(it.userId) }.distinct()
            cacheL2Keys.forEach { cacheL2Key ->
                val rMap = redissonClient.getMap<String, Set<String>>(cacheL2Key)
                rMap.delete()
            }

            logger.info("Invalidated permission cache for userMenus: $userMenus")
        }
    }

    override fun verifyByMergeUserMenuAction(param: VerifyActionParam): Boolean {
        val dynamicActions = getDynamicAction(param)
        if (dynamicActions.isEmpty())
            return false//forbidden
        val staticActions = param.staticActions
        val isPermitted = if (param.strict) {
            // strict: must match exactly
            dynamicActions == staticActions
        } else {
            // non-strict (default): must contain all required
            dynamicActions.containsAll(staticActions)
        }
        return isPermitted
    }

    //Cache L1 size nho
    //Thoi gian song ngan
    //Tang hieu nang khi hot
    //Giup giam ap luc len bang thong & resource server Redis
    fun getCacheL1(param: VerifyActionParam): Set<String>? {
        //Check L1
        return caffeineCache.getIfPresent(
            CACHE_L1_KEY_FORMAT.format(param.userId, param.siteId, param.menuId)
        )
    }

    fun getCacheL2(param: VerifyActionParam): Set<String>? {
        //Check L2
        val rMap = redissonClient.getMap<String, Set<String>>(CACHE_L2_KEY_FORMAT.format(param.userId))
        val fieldKey = CACHE_L2_FIELD_FORMAT.format(param.siteId, param.menuId)
        return rMap.get(fieldKey)?.let {
            caffeineCache.put(CACHE_L1_KEY_FORMAT.format(param.userId, param.siteId, param.menuId), it)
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

                val actions = securityJDBCClient.findAllActions().associateBy { it.id }

            val dynamicActions = securityJDBCClient.mergeAllActionByMenuIdAndUserId(
                param.menuId, param.userId, param.siteId
            ).mapNotNull {
                    actions[it.actionId!!]?.code
                }.toSet()
                if (dynamicActions.isEmpty()) return@withLock dynamicActions

                caffeineCache.put(CACHE_L1_KEY_FORMAT.format(param.userId, param.siteId, param.menuId), dynamicActions)

                //Khi bạn gọi rMap.put(field, value) (hoặc fastPut) trên Redisson RMap / RMapCache:
                //Nếu Redis key (tên map) chưa tồn tại → Redis sẽ tạo key này.
                //Field và value bạn truyền sẽ được lưu dưới dạng field/value của hash.
                //Nghĩa là chỉ cần set 1 field, Redis tự động tạo key map nếu chưa có.
                val l2Key = CACHE_L2_KEY_FORMAT.format(param.userId)
                val rMap = redissonClient.getMap<String, Set<String>>(l2Key)
                val fieldKey = CACHE_L2_FIELD_FORMAT.format(param.siteId, param.menuId)
                val success = rMap.fastPut(fieldKey, dynamicActions)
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
