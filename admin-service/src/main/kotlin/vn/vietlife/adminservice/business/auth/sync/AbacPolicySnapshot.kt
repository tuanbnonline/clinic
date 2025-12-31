package vn.vietlife.adminservice.business.auth.sync

import org.springframework.stereotype.Component
import vn.vietlife.core.payload.request.SyncPolicyRequest

@Component
class AbacPolicySnapshot {

    @Volatile
    var requests: List<SyncPolicyRequest> = emptyList()
}
