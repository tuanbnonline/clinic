package vn.vietlife.adminservice.business.auth.sync

import org.springframework.stereotype.Component

@Component
class AbacSyncState {
    @Volatile
    var synced: Boolean = false
}
