package vn.vietlife.adminservice.business.auth.sync

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import vn.vietlife.utils.feign.common.AbacClient

@Component
class AbacStartupSync(
    private val abacClient: AbacClient,
    private val snapshot: AbacPolicySnapshot,
    private val syncState: AbacSyncState
) {

    @Scheduled(initialDelay = 5_000, fixedDelay = 30_000)
    @SchedulerLock(name = "abacStartupSync", lockAtLeastFor = "5s", lockAtMostFor = "25s")
    fun syncPoliciesIfNeeded() {

        if (syncState.synced) return

        val requests = snapshot.requests
        if (requests.isEmpty()) return

        try {
            abacClient.syncPoliciesBatch(requests)
            syncState.synced = true
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }
}
