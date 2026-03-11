package vn.vietlife.core.payload.request

import vn.vietlife.core.config.Action

data class AbacDecisionRequest(
    val subject: Map<String, Any>,
    val resource: Map<String, Any?>,
    val action: Action,
    val environment: Map<String, Any>? = emptyMap()
)
