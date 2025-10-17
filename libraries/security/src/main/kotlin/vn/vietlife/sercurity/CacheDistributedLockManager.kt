package vn.vietlife.sercurity

import org.redisson.api.RedissonClient
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import java.util.concurrent.locks.ReentrantLock

@Component
class CacheDistributedLockManager(private val redisson: RedissonClient) {
    private val localLocks = ConcurrentHashMap<String, ReentrantLock>()

    fun <T> withLock(key: String, block: () -> T): T {
        val localLock = localLocks.computeIfAbsent(key) { ReentrantLock() }
        val distLock = redisson.getLock("lock:$key")

        localLock.lock()
        try {
            if (distLock.tryLock(3, 9, TimeUnit.SECONDS)) {
                try {
                    return block()
                } finally {
                    distLock.unlock()
                }
            } else {
                throw IllegalStateException("Cannot acquire distributed lock for $key")
            }
        } finally {
            localLock.unlock()
        }
    }
}