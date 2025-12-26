package vn.vietlife.adminservice.business.auth.sync

import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class AbacPolicyLoader(
    private val builder: AbacPolicySnapshotBuilder,
    private val snapshot: AbacPolicySnapshot
) {
    @EventListener(ApplicationReadyEvent::class)
    fun loadOnce() {
        snapshot.requests = builder.build()
    }
}
