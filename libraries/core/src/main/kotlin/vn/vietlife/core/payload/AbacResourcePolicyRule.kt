package vn.vietlife.core.payload

import com.fasterxml.jackson.databind.JsonNode
import vn.vietlife.core.constant.admin.ResourcePolicyOperandSource
import vn.vietlife.core.constant.admin.ResourcePolicyOperandType
import vn.vietlife.core.constant.admin.ResourcePolicyOperator
import java.util.*

data class AbacResourcePolicyRule(
    var id: UUID? = null,
    var leftOperandSource: ResourcePolicyOperandSource? = null,
    var leftOperandAttribute: String? = null,
    var operator: ResourcePolicyOperator? = null,
    var rightOperandType: ResourcePolicyOperandType? = null,
    var rightOperandValue: JsonNode? = null,
    var groupOrder: Int? = null,
    var ruleOrder: Int? = null,
) {
}