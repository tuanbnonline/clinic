package vn.vietlife.core.payload

import vn.vietlife.core.constant.admin.ResourcePolicyEffect
import java.util.*

data class AbacResourcePolicy(
    var id: UUID? = null,
    var effect: ResourcePolicyEffect,
    var priority: Int? = 0,
    var rules: List<AbacResourcePolicyRule> = listOf()
) {
}