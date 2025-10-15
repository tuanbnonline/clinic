package vn.vietlife.sercurity

import com.fasterxml.jackson.databind.ObjectMapper
import com.github.benmanes.caffeine.cache.Cache
import org.redisson.api.RedissonClient
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import vn.vietlife.sercurity.dto.VerifyActionParam
import java.util.*


@Component
class CacheAsideSecurityService(
    val caffeineCache: Cache<String, Set<String>>,//L1
    val redissonClient: RedissonClient,//L2 Redis
    val cacheDistributedLockManager: CacheDistributedLockManager,
    val securityJDBCTemplate: SecurityJDBCTemplate,//DB
    val objectMapper: ObjectMapper
) : DataSourceSecurityService {
    val logger = LoggerFactory.getLogger(this::class.java)
    val cacheL1Key = "user:%s%s" //caffeine
    val cacheL2Key = "user:%s" //Redis
    override fun verifyByMergeUserMenuAction(param: VerifyActionParam) {
        val dynamicActions = getDynamicAction(param)
        verify(param.staticActions.toSet(), dynamicActions)
    }

    //Cache L1 size nho
    //Thoi gian song ngan
    //Tang hieu nang khi hot
    //Giup giam ap luc len bang thong & resource server Redis
    fun getCacheL1(param: VerifyActionParam): Set<String>? {
        //Check L1
        return caffeineCache.getIfPresent(
            cacheL1Key.format(param.userId, param.menuId)
        )
    }

    fun getCacheL2(param: VerifyActionParam): Set<String>? {
        //Check L2
        val rMap = redissonClient.getMap<UUID, Set<String>>(cacheL2Key.format(param.userId))
        return rMap.get(param.menuId)?.let {
            caffeineCache.put(cacheL1Key.format(param.userId, param.menuId), it)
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
        return cacheDistributedLockManager.withLock(cacheL2Key.format(param.userId)) {
            //Khi Service A release lock Service B se goi vao -
            // get L1 - L2 de tranh Service B load DB va cap nhat Cache lai
            getCacheL1(param)?.let { return@withLock it }
            getCacheL2(param)?.let { return@withLock it }

            val dynamicActions = securityJDBCTemplate.mergeAllActionByMenuIdAndUserId(
                param.menuId,
                param.userId
            ).map {
                it.action!!
            }.toSet()
            if (dynamicActions.isEmpty())
                return@withLock dynamicActions

            caffeineCache.put(cacheL1Key.format(param.userId, param.menuId), dynamicActions)
            val rMap = redissonClient.getMap<UUID, Set<String>>(cacheL2Key.format(param.userId))
            val success = rMap.fastPut(param.menuId, dynamicActions)
            if (!success) {
                logger.error("Can't fastPut Redis action menu: ${param.menuId}")
            }
            return@withLock dynamicActions
        }
    }

    fun verify(staticActions: Set<String>, dynamicActions: Set<String>) {
        if (dynamicActions.isEmpty())
            throw forbidden

        //Merge action cua cac ROLE
        val actions = staticActions - dynamicActions

        val isPermitted = actions.isEmpty()
        if (!isPermitted)
            throw forbidden
    }


}
