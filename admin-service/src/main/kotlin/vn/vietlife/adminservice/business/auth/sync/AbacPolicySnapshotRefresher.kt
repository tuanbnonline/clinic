package vn.vietlife.adminservice.business.auth.sync

import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class AbacPolicySnapshotRefresher(
    private val abacPolicySnapshot: AbacPolicySnapshot,
    private val abacPolicySnapshotBuilder: AbacPolicySnapshotBuilder,
    private val abacSyncState: AbacSyncState
) {
    @EventListener(PolicyChangedEvent::class)
    fun onPolicyChanged() {
        abacPolicySnapshot.requests = abacPolicySnapshotBuilder.build()
        abacSyncState.synced = false
    }
}
