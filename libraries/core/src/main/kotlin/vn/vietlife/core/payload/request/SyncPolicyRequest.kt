package vn.vietlife.core.payload.request

import vn.vietlife.core.payload.AbacResourcePolicy

data class SyncPolicyRequest(
    val resourceCode: String,
    val actionCode: String,
    val policies: List<AbacResourcePolicy>
)